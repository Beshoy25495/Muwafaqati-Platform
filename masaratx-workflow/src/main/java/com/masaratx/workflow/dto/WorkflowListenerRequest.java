package com.masaratx.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowListenerRequest {
    
    private String eventType;
    
    private String actionCode;
    
    private String listenerType;
    
    private String conditionsJson;
    
    private String configJson;
    
    private Boolean enabled;
}

