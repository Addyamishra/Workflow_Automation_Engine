package com.example.workflow.dto.response;

import com.example.workflow.enums.WorkflowStatus;
import java.time.Instant;

public class WorkflowResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final WorkflowStatus status;
    private final Integer version;
    private final Instant createdAt;
    private final Instant updatedAt;

    public WorkflowResponse(
            Long id,
            String name,
            String description,
            WorkflowStatus status,
            Integer version,
            Instant createdAt,
            Instant updatedAt) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.status = status;
        this.version = version;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public WorkflowStatus getStatus() {
        return status;
    }

    public Integer getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
