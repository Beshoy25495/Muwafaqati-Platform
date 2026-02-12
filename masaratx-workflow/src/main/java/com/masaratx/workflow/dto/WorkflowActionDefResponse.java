package com.masaratx.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowActionDefResponse {
    
    private Long id;
    
    private String actionCode;
    
    private String displayName;
    
    private String actionType;
    
    private String nextStepStrategy;
    
    private Boolean requiresComment;
    
    private Boolean requiresAttachment;
    
    private Integer displayOrder;
}

