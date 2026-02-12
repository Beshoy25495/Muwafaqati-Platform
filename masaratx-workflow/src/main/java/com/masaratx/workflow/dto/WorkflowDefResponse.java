package com.masaratx.workflow.dto;

import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowDefResponse {
    
    private Long id;
    
    private Long organizationId;
    
    private String code;
    
    private String name;

    @Version
    private Integer version;
    
    private String status;
    
    private Long parentWorkflowId;
    
    private LocalDateTime createdAt;
    
    private List<WorkflowStepDefResponse> steps;
}

