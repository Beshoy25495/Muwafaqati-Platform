package com.masaratx.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowViewDefRequest {
    
    private String viewType;
    
    private String uiSchemaJson;
    
    private Boolean active;
}

