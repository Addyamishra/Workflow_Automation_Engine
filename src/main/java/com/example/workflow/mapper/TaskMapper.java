package com.example.workflow.mapper;

import com.example.workflow.domain.Task;
import com.example.workflow.domain.Workflow;
import com.example.workflow.dto.request.CreateTaskRequest;
import com.example.workflow.dto.response.TaskResponse;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    private static final int DEFAULT_RETRY_COUNT = 0;
    private static final int DEFAULT_TIMEOUT_SECONDS = 300;

    public Task toEntity(CreateTaskRequest request, Workflow workflow) {
        Task task = new Task();
        task.setWorkflow(workflow);
        task.setName(request.getName().trim());
        task.setTaskType(request.getTaskType());
        task.setConfigJson(request.getConfigJson());
        task.setRetryCount(request.getRetryCount() != null ? request.getRetryCount() : DEFAULT_RETRY_COUNT);
        task.setTimeoutSeconds(
                request.getTimeoutSeconds() != null ? request.getTimeoutSeconds() : DEFAULT_TIMEOUT_SECONDS);
        return task;
    }

    public TaskResponse toResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getWorkflow().getId(),
                task.getName(),
                task.getTaskType(),
                task.getConfigJson(),
                task.getRetryCount(),
                task.getTimeoutSeconds(),
                task.getCreatedAt(),
                task.getUpdatedAt());
    }
}
