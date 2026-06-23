package com.example.workflow.service;

import com.example.workflow.domain.TaskDependency;
import com.example.workflow.repository.TaskDependencyRepository;
import com.example.workflow.repository.TaskRepository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CycleDetectionService {

    private enum VisitState {
        UNVISITED,
        VISITING,
        VISITED
    }

    private final TaskRepository taskRepository;
    private final TaskDependencyRepository taskDependencyRepository;

    public CycleDetectionService(
            TaskRepository taskRepository, TaskDependencyRepository taskDependencyRepository) {
        this.taskRepository = taskRepository;
        this.taskDependencyRepository = taskDependencyRepository;
    }

    @Transactional(readOnly = true)
    public boolean hasCycle(Long workflowId) {
        Map<Long, List<Long>> adjacency = buildSuccessorAdjacency(workflowId);
        Set<Long> allTaskIds = loadAllTaskIds(workflowId);
        Map<Long, VisitState> states = new HashMap<>();

        for (Long taskId : allTaskIds) {
            states.putIfAbsent(taskId, VisitState.UNVISITED);
        }

        for (Long taskId : allTaskIds) {
            if (states.get(taskId) == VisitState.UNVISITED && detectCycleDfs(taskId, adjacency, states)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public boolean wouldCreateCycle(Long workflowId, Long parentTaskId, Long childTaskId) {
        Map<Long, List<Long>> adjacency = buildSuccessorAdjacency(workflowId);
        Set<Long> visited = new HashSet<>();
        return canReach(childTaskId, parentTaskId, adjacency, visited);
    }

    private Map<Long, List<Long>> buildSuccessorAdjacency(Long workflowId) {
        Map<Long, List<Long>> adjacency = new HashMap<>();
        for (TaskDependency dependency : taskDependencyRepository.findByWorkflowId(workflowId)) {
            Long predecessorId = dependency.getPredecessor().getId();
            Long successorId = dependency.getSuccessor().getId();
            adjacency.computeIfAbsent(predecessorId, ignored -> new ArrayList<>()).add(successorId);
        }
        return adjacency;
    }

    private Set<Long> loadAllTaskIds(Long workflowId) {
        Set<Long> taskIds = new HashSet<>();
        taskRepository.findByWorkflowIdOrderByNameAsc(workflowId).forEach(task -> taskIds.add(task.getId()));
        return taskIds;
    }

    private boolean detectCycleDfs(
            Long current, Map<Long, List<Long>> adjacency, Map<Long, VisitState> states) {
        states.put(current, VisitState.VISITING);

        for (Long successor : adjacency.getOrDefault(current, List.of())) {
            VisitState successorState = states.getOrDefault(successor, VisitState.UNVISITED);
            if (successorState == VisitState.VISITING) {
                return true;
            }
            if (successorState == VisitState.UNVISITED
                    && detectCycleDfs(successor, adjacency, states)) {
                return true;
            }
        }

        states.put(current, VisitState.VISITED);
        return false;
    }

    private boolean canReach(
            Long current, Long target, Map<Long, List<Long>> adjacency, Set<Long> visited) {
        if (current.equals(target)) {
            return true;
        }
        if (!visited.add(current)) {
            return false;
        }
        for (Long successor : adjacency.getOrDefault(current, List.of())) {
            if (canReach(successor, target, adjacency, visited)) {
                return true;
            }
        }
        return false;
    }
}
