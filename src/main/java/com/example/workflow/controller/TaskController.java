package com.example.workflow.controller;

import com.example.workflow.dto.request.CreateTaskRequest;
import com.example.workflow.dto.response.TaskResponse;
import com.example.workflow.service.TaskService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/workflows/{workflowId}/tasks")
    public ResponseEntity<TaskResponse> create(
            @PathVariable Long workflowId,
            @Valid @RequestBody CreateTaskRequest request) {
        TaskResponse response = taskService.create(workflowId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/workflows/{workflowId}/tasks")
    public ResponseEntity<List<TaskResponse>> listByWorkflow(@PathVariable Long workflowId) {
        return ResponseEntity.ok(taskService.listByWorkflowId(workflowId));
    }

    @GetMapping("/tasks/{id}")
    public ResponseEntity<TaskResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(taskService.getById(id));
    }

    @DeleteMapping("/tasks/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
