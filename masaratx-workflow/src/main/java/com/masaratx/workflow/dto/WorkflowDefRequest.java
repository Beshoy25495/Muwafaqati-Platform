package com.masaratx.workflow.dto;

import jakarta.persistence.Version;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowDefRequest {
    
    @NotBlank(message = "Workflow code is required")
    private String code;
    
    @NotBlank(message = "Workflow name is required")
    private String name;

    @Version
    private Integer version;
    
    @NotNull(message = "Organization ID is required")
    private Long organizationId;
    
    private Long parentWorkflowId;
    
    private List<WorkflowStepDefRequest> steps;
    
    private List<WorkflowViewDefRequest> views;
    
    private List<WorkflowListenerRequest> listeners;
}

