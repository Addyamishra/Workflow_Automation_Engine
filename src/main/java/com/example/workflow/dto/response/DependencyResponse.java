package com.example.workflow.dto.response;

import java.time.Instant;

public class DependencyResponse {

    private final Long id;
    private final Long workflowId;
    private final Long parentTaskId;
    private final Long childTaskId;
    private final Instant createdAt;

    public DependencyResponse(
            Long id, Long workflowId, Long parentTaskId, Long childTaskId, Instant createdAt) {
        this.id = id;
        this.workflowId = workflowId;
        this.parentTaskId = parentTaskId;
        this.childTaskId = childTaskId;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public Long getWorkflowId() {
        return workflowId;
    }

    public Long getParentTaskId() {
        return parentTaskId;
    }

    public Long getChildTaskId() {
        return childTaskId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
