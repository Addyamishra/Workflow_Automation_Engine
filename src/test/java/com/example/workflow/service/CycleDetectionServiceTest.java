package com.example.workflow.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import com.example.workflow.domain.Task;
import com.example.workflow.domain.TaskDependency;
import com.example.workflow.domain.Workflow;
import com.example.workflow.repository.TaskDependencyRepository;
import com.example.workflow.repository.TaskRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CycleDetectionServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskDependencyRepository taskDependencyRepository;

    private CycleDetectionService cycleDetectionService;

    @BeforeEach
    void setUp() {
        cycleDetectionService = new CycleDetectionService(taskRepository, taskDependencyRepository);
    }

    @Test
    void hasCycleReturnsFalseForAcyclicGraph() {
        long workflowId = 1L;
        Task taskA = task(workflowId, 10L, "A");
        Task taskB = task(workflowId, 11L, "B");
        Task taskC = task(workflowId, 12L, "C");

        when(taskRepository.findByWorkflowIdOrderByNameAsc(workflowId)).thenReturn(List.of(taskA, taskB, taskC));
        when(taskDependencyRepository.findByWorkflowId(workflowId))
                .thenReturn(List.of(dependency(workflowId, taskA, taskB), dependency(workflowId, taskB, taskC)));

        assertFalse(cycleDetectionService.hasCycle(workflowId));
    }

    @Test
    void hasCycleReturnsTrueWhenGraphContainsCycle() {
        long workflowId = 1L;
        Task taskA = task(workflowId, 10L, "A");
        Task taskB = task(workflowId, 11L, "B");

        when(taskRepository.findByWorkflowIdOrderByNameAsc(workflowId)).thenReturn(List.of(taskA, taskB));
        when(taskDependencyRepository.findByWorkflowId(workflowId))
                .thenReturn(List.of(dependency(workflowId, taskA, taskB), dependency(workflowId, taskB, taskA)));

        assertTrue(cycleDetectionService.hasCycle(workflowId));
    }

    @Test
    void wouldCreateCycleReturnsTrueWhenChildCanReachParent() {
        long workflowId = 1L;
        Task taskA = task(workflowId, 10L, "A");
        Task taskB = task(workflowId, 11L, "B");
        Task taskC = task(workflowId, 12L, "C");

        when(taskDependencyRepository.findByWorkflowId(workflowId))
                .thenReturn(List.of(dependency(workflowId, taskB, taskC), dependency(workflowId, taskC, taskA)));

        assertTrue(cycleDetectionService.wouldCreateCycle(workflowId, 10L, 11L));
    }

    @Test
    void wouldCreateCycleReturnsFalseForValidEdge() {
        long workflowId = 1L;
        Task taskA = task(workflowId, 10L, "A");
        Task taskB = task(workflowId, 11L, "B");
        Task taskC = task(workflowId, 12L, "C");

        when(taskDependencyRepository.findByWorkflowId(workflowId))
                .thenReturn(List.of(dependency(workflowId, taskA, taskB)));

        assertFalse(cycleDetectionService.wouldCreateCycle(workflowId, 11L, 12L));
    }

    private Task task(long workflowId, long taskId, String name) {
        Workflow workflow = new Workflow();
        workflow.setId(workflowId);

        Task task = new Task();
        task.setId(taskId);
        task.setName(name);
        task.setWorkflow(workflow);
        return task;
    }

    private TaskDependency dependency(long workflowId, Task predecessor, Task successor) {
        Workflow workflow = new Workflow();
        workflow.setId(workflowId);

        TaskDependency dependency = new TaskDependency();
        dependency.setWorkflow(workflow);
        dependency.setPredecessor(predecessor);
        dependency.setSuccessor(successor);
        return dependency;
    }
}
