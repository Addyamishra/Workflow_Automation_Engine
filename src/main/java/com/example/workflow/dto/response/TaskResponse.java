package com.example.workflow.dto.response;

import com.example.workflow.enums.TaskType;
import java.time.Instant;

public class TaskResponse {

    private final Long id;
    private final Long workflowId;
    private final String name;
    private final TaskType taskType;
    private final String configJson;
    private final Integer retryCount;
    private final Integer timeoutSeconds;
    private final Instant createdAt;
    private final Instant updatedAt;

    public TaskResponse(
            Long id,
            Long workflowId,
            String name,
            TaskType taskType,
            String configJson,
            Integer retryCount,
            Integer timeoutSeconds,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.workflowId = workflowId;
        this.name = name;
        this.taskType = taskType;
        this.configJson = configJson;
        this.retryCount = retryCount;
        this.timeoutSeconds = timeoutSeconds;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getWorkflowId() {
        return workflowId;
    }

    public String getName() {
        return name;
    }

    public TaskType getTaskType() {
        return taskType;
    }

    public String getConfigJson() {
        return configJson;
    }

    public Integer getRetryCount() {
        return retryCount;
    }

    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
