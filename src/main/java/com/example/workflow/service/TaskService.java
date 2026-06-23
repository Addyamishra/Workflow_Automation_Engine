package com.example.workflow.service;

import com.example.workflow.domain.Task;
import com.example.workflow.domain.Workflow;
import com.example.workflow.dto.request.CreateTaskRequest;
import com.example.workflow.dto.response.TaskResponse;
import com.example.workflow.exception.DuplicateResourceException;
import com.example.workflow.exception.InvalidRequestException;
import com.example.workflow.exception.ResourceNotFoundException;
import com.example.workflow.mapper.TaskMapper;
import com.example.workflow.repository.TaskRepository;
import com.example.workflow.repository.WorkflowRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TaskService {

    private final WorkflowRepository workflowRepository;
    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;
    private final ObjectMapper objectMapper;

    public TaskService(
            WorkflowRepository workflowRepository,
            TaskRepository taskRepository,
            TaskMapper taskMapper,
            ObjectMapper objectMapper) {
        this.workflowRepository = workflowRepository;
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public TaskResponse create(Long workflowId, CreateTaskRequest request) {
        Workflow workflow = workflowRepository.findById(workflowId)
                .orElseThrow(() -> new ResourceNotFoundException("Workflow not found with id: " + workflowId));

        String name = request.getName().trim();
        validateConfigJson(request.getConfigJson());

        if (taskRepository.existsByWorkflowIdAndName(workflowId, name)) {
            throw new DuplicateResourceException(
                    "Task with name '%s' already exists in workflow %d".formatted(name, workflowId));
        }

        Task task = taskMapper.toEntity(request, workflow);
        try {
            task = taskRepository.save(task);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(
                    "Task with name '%s' already exists in workflow %d".formatted(name, workflowId));
        }
        return taskMapper.toResponse(task);
    }

    @Transactional(readOnly = true)
    public TaskResponse getById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.toResponse(task);
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> listByWorkflowId(Long workflowId) {
        if (!workflowRepository.existsById(workflowId)) {
            throw new ResourceNotFoundException("Workflow not found with id: " + workflowId);
        }
        return taskRepository.findByWorkflowIdOrderByNameAsc(workflowId).stream()
                .map(taskMapper::toResponse)
                .toList();
    }

    @Transactional
    public void delete(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    private void validateConfigJson(String configJson) {
        try {
            objectMapper.readTree(configJson);
        } catch (JsonProcessingException ex) {
            throw new InvalidRequestException("configJson must be valid JSON");
        }
    }
}
