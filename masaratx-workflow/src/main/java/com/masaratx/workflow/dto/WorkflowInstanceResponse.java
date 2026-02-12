package com.masaratx.workflow.dto;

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
public class WorkflowInstanceResponse {
    
    private Long id;
    
    private Long organizationId;
    
    private Long workflowDefId;
    
    private String workflowCode;
    
    private String workflowName;
    
    private Long parentInstanceId;
    
    private String status;
    
    private String data;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime completedAt;
    
    private List<StepInstanceResponse> steps;
    
    private List<TimelineEventResponse> timelineEvents;
}

