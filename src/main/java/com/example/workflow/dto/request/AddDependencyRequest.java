package com.example.workflow.dto.request;

import jakarta.validation.constraints.NotNull;

public class AddDependencyRequest {

    @NotNull(message = "Parent task id is required")
    private Long parentTaskId;

    public Long getParentTaskId() {
        return parentTaskId;
    }

    public void setParentTaskId(Long parentTaskId) {
        this.parentTaskId = parentTaskId;
    }
}
