package com.example.workflow.mapper;

import com.example.workflow.domain.Task;
import com.example.workflow.domain.TaskDependency;
import com.example.workflow.domain.Workflow;
import com.example.workflow.dto.response.DependencyResponse;
import org.springframework.stereotype.Component;

@Component
public class DependencyMapper {

    public TaskDependency toEntity(Task parent, Task child, Workflow workflow) {
        TaskDependency dependency = new TaskDependency();
        dependency.setWorkflow(workflow);
        dependency.setPredecessor(parent);
        dependency.setSuccessor(child);
        return dependency;
    }

    public DependencyResponse toResponse(TaskDependency dependency) {
        return new DependencyResponse(
                dependency.getId(),
                dependency.getWorkflow().getId(),
                dependency.getPredecessor().getId(),
                dependency.getSuccessor().getId(),
                dependency.getCreatedAt());
    }
}
