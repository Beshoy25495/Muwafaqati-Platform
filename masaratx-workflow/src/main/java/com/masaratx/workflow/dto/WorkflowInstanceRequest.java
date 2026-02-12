package com.masaratx.workflow.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowInstanceRequest {
    
    @NotNull(message = "Workflow definition ID is required")
    private Long workflowDefId;
    
    @NotNull(message = "Organization ID is required")
    private Long organizationId;
    
    private Long parentInstanceId;
    
    private String data; // JSON string
}

