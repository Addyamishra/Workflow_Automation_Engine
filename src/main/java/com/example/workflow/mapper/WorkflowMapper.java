package com.example.workflow.mapper;

import com.example.workflow.domain.Workflow;
import com.example.workflow.dto.request.CreateWorkflowRequest;
import com.example.workflow.dto.response.WorkflowResponse;
import org.springframework.stereotype.Component;

@Component
public class WorkflowMapper {

    public Workflow toEntity(CreateWorkflowRequest request) {
        Workflow workflow = new Workflow();
        workflow.setName(request.getName().trim());
        workflow.setDescription(request.getDescription());
        return workflow;
    }

    public WorkflowResponse toResponse(Workflow workflow) {
        return new WorkflowResponse(
                workflow.getId(),
                workflow.getName(),
                workflow.getDescription(),
                workflow.getStatus(),
                workflow.getVersion(),
                workflow.getCreatedAt(),
                workflow.getUpdatedAt());
    }
}
