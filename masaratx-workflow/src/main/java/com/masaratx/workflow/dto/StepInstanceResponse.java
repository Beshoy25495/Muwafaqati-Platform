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
public class StepInstanceResponse {
    
    private Long id;
    
    private Long stepDefId;
    
    private String stepCode;
    
    private String stepName;
    
    private String status;
    
    private Long assignedTo;
    
    private String parallelGroup;
    
    private LocalDateTime startedAt;
    
    private LocalDateTime completedAt;
    
    private List<StepActionInstanceResponse> actions;
}

