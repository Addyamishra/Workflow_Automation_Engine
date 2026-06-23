package com.example.workflow.controller;

import com.example.workflow.dto.request.AddDependencyRequest;
import com.example.workflow.dto.response.DependencyResponse;
import com.example.workflow.service.DependencyService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/tasks")
public class DependencyController {

    private final DependencyService dependencyService;

    public DependencyController(DependencyService dependencyService) {
        this.dependencyService = dependencyService;
    }

    @PostMapping("/{taskId}/dependencies")
    public ResponseEntity<DependencyResponse> addDependency(
            @PathVariable Long taskId,
            @Valid @RequestBody AddDependencyRequest request) {
        DependencyResponse response = dependencyService.addDependency(taskId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
