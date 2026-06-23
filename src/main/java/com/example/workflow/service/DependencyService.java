package com.example.workflow.service;

import com.example.workflow.domain.Task;
import com.example.workflow.domain.TaskDependency;
import com.example.workflow.dto.request.AddDependencyRequest;
import com.example.workflow.dto.response.DependencyResponse;
import com.example.workflow.exception.CyclicDependencyException;
import com.example.workflow.exception.DuplicateResourceException;
import com.example.workflow.exception.InvalidRequestException;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.mapper.DependencyMapper;
import com.example.workflow.repository.TaskDependencyRepository;
import com.example.workflow.repository.TaskRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DependencyService {

    private final TaskRepository taskRepository;
    private final TaskDependencyRepository taskDependencyRepository;
    private final DependencyMapper dependencyMapper;
    private final CycleDetectionService cycleDetectionService;

    public DependencyService(
            TaskRepository taskRepository,
            TaskDependencyRepository taskDependencyRepository,
            DependencyMapper dependencyMapper,
            CycleDetectionService cycleDetectionService) {
        this.taskRepository = taskRepository;
        this.taskDependencyRepository = taskDependencyRepository;
        this.dependencyMapper = dependencyMapper;
        this.cycleDetectionService = cycleDetectionService;
    }

    @Transactional
    public DependencyResponse addDependency(Long childTaskId, AddDependencyRequest request) {
        Task child = taskRepository.findById(childTaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + childTaskId));

        Long parentTaskId = request.getParentTaskId();
        if (parentTaskId.equals(childTaskId)) {
            throw new InvalidRequestException("A task cannot depend on itself");
        }

        Task parent = taskRepository.findById(parentTaskId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent task not found with id: " + parentTaskId));

        Long workflowId = child.getWorkflow().getId();
        if (!parent.getWorkflow().getId().equals(workflowId)) {
            throw new InvalidRequestException("Parent and child tasks must belong to the same workflow");
        }

        if (taskDependencyRepository.existsByWorkflowIdAndPredecessorIdAndSuccessorId(
                workflowId, parentTaskId, childTaskId)) {
            throw new DuplicateResourceException(
                    "Dependency from task %d to task %d already exists".formatted(parentTaskId, childTaskId));
        }

        if (cycleDetectionService.wouldCreateCycle(workflowId, parentTaskId, childTaskId)) {
            throw new CyclicDependencyException(
                    "Adding dependency from task %d to task %d would introduce a cycle"
                            .formatted(parentTaskId, childTaskId));
        }

        TaskDependency dependency = dependencyMapper.toEntity(parent, child, child.getWorkflow());
        try {
            dependency = taskDependencyRepository.save(dependency);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(
                    "Dependency from task %d to task %d already exists".formatted(parentTaskId, childTaskId));
        }
        return dependencyMapper.toResponse(dependency);
    }
}
