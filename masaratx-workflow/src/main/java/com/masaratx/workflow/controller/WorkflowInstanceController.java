package com.masaratx.workflow.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.infrastructure.idempotency.annotation.Idempotent;
import com.masaratx.workflow.dto.StepActionRequest;
import com.masaratx.workflow.dto.WorkflowInstanceRequest;
import com.masaratx.workflow.dto.WorkflowInstanceResponse;
import com.masaratx.workflow.entity.StepInstance;
import com.masaratx.workflow.service.WorkflowInstanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflow-instances")
@RequiredArgsConstructor
public class WorkflowInstanceController {
    
    private final WorkflowInstanceService workflowInstanceService;
    
    @PostMapping
    @Idempotent(expiryHours = 24) // Idempotent for 24 hours
    public ResponseEntity<BaseResponse<WorkflowInstanceResponse>> createInstance(
            @Valid @RequestBody WorkflowInstanceRequest request) {
        WorkflowInstanceResponse response = workflowInstanceService.createInstance(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Workflow instance created successfully", response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<WorkflowInstanceResponse>> getInstance(@PathVariable Long id) {
        WorkflowInstanceResponse response = workflowInstanceService.getInstanceById(id);
        return ResponseEntity.ok(BaseResponse.success(response));
    }
    
    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<BaseResponse<List<WorkflowInstanceResponse>>> getInstancesByOrganization(
            @PathVariable Long organizationId) {
        List<WorkflowInstanceResponse> instances = workflowInstanceService.getInstancesByOrganization(organizationId);
        return ResponseEntity.ok(BaseResponse.success(instances));
    }
    
    @PostMapping("/actions")
    @Idempotent(expiryHours = 24) // Idempotent for 24 hours
    public ResponseEntity<BaseResponse<WorkflowInstanceResponse>> executeAction(
            @Valid @RequestBody StepActionRequest request) {
        WorkflowInstanceResponse response = workflowInstanceService.executeAction(request);
        return ResponseEntity.ok(BaseResponse.success("Action executed successfully", response));
    }
    
    @GetMapping("/tasks/user/{userId}")
    public ResponseEntity<BaseResponse<List<StepInstance>>> getPendingTasks(@PathVariable Long userId) {
        List<StepInstance> tasks = workflowInstanceService.getPendingTasksForUser(userId);
        return ResponseEntity.ok(BaseResponse.success(tasks));
    }
}

