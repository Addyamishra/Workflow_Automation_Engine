package com.example.workflow.service;

import com.example.workflow.domain.Workflow;
import com.example.workflow.dto.request.CreateWorkflowRequest;
import com.example.workflow.dto.response.WorkflowResponse;
import com.example.workflow.exception.DuplicateResourceException;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.mapper.WorkflowMapper;
import com.example.workflow.repository.WorkflowRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WorkflowService {

    private final WorkflowRepository workflowRepository;
    private final WorkflowMapper workflowMapper;

    public WorkflowService(WorkflowRepository workflowRepository, WorkflowMapper workflowMapper) {
        this.workflowRepository = workflowRepository;
        this.workflowMapper = workflowMapper;
    }

    @Transactional
    public WorkflowResponse create(CreateWorkflowRequest request) {
        String name = request.getName().trim();
        if (workflowRepository.existsByName(name)) {
            throw new DuplicateResourceException("Workflow with name '%s' already exists".formatted(name));
        }

        Workflow workflow = workflowMapper.toEntity(request);
        try {
            workflow = workflowRepository.save(workflow);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Workflow with name '%s' already exists".formatted(name));
        }
        return workflowMapper.toResponse(workflow);
    }

    @Transactional(readOnly = true)
    public WorkflowResponse getById(Long id) {
        Workflow workflow = workflowRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + id));
        return workflowMapper.toResponse(workflow);
    }

    @Transactional(readOnly = true)
    public Page<WorkflowResponse> list(Pageable pageable) {
        return workflowRepository.findAll(pageable).map(workflowMapper::toResponse);
    }

    @Transactional
    public void delete(Long id) {
        if (!workflowRepository.existsById(id)) {
            throw new ResourceNotFoundException("Workflow not found with id: " + id);
        }
        workflowRepository.deleteById(id);
    }
}
