package com.masaratx.workflow.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.infrastructure.idempotency.annotation.Idempotent;
import com.masaratx.workflow.dto.WorkflowDefRequest;
import com.masaratx.workflow.dto.WorkflowDefResponse;
import com.masaratx.workflow.service.WorkflowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workflows")
@RequiredArgsConstructor
public class WorkflowController {
    
    private final WorkflowService workflowService;
    
    @PostMapping
    @Idempotent(expiryHours = 48) // Idempotent for 48 hours
    public ResponseEntity<BaseResponse<WorkflowDefResponse>> createWorkflow(
            @Valid @RequestBody WorkflowDefRequest request) {
        WorkflowDefResponse response = workflowService.createWorkflow(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Workflow created successfully", response));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<WorkflowDefResponse>> getWorkflow(@PathVariable Long id) {
        WorkflowDefResponse response = workflowService.getWorkflowById(id);
        return ResponseEntity.ok(BaseResponse.success(response));
    }
    
    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<BaseResponse<List<WorkflowDefResponse>>> getWorkflowsByOrganization(
            @PathVariable Long organizationId) {
        List<WorkflowDefResponse> workflows = workflowService.getWorkflowsByOrganization(organizationId);
        return ResponseEntity.ok(BaseResponse.success(workflows));
    }
    
    @GetMapping("/organization/{organizationId}/code/{code}")
    public ResponseEntity<BaseResponse<WorkflowDefResponse>> getWorkflowByCode(
            @PathVariable Long organizationId,
            @PathVariable String code) {
        WorkflowDefResponse response = workflowService.getWorkflowByCode(organizationId, code);
        return ResponseEntity.ok(BaseResponse.success(response));
    }
    
    @PutMapping("/{id}/activate")
    public ResponseEntity<BaseResponse<WorkflowDefResponse>> activateWorkflow(@PathVariable Long id) {
        WorkflowDefResponse response = workflowService.activateWorkflow(id);
        return ResponseEntity.ok(BaseResponse.success("Workflow activated", response));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteWorkflow(@PathVariable Long id) {
        workflowService.deleteWorkflow(id);
        return ResponseEntity.ok(BaseResponse.success("Workflow deleted", null));
    }
}

