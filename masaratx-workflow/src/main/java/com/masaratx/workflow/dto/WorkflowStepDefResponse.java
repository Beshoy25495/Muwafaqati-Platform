package com.masaratx.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowStepDefResponse {
    
    private Long id;
    
    private String stepCode;
    
    private String name;
    
    private Integer stepOrder;
    
    private String approverType;
    
    private String approverValue;
    
    private Boolean isChildWorkflow;
    
    private String childWorkflowCode;
    
    private Integer slaHours;
    
    private String parallelGroup;
    
    private List<WorkflowActionDefResponse> actions;
}

