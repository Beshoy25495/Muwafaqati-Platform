package com.masaratx.workflow.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StepActionInstanceResponse {
    
    private Long id;
    
    private String actionCode;
    
    private Long actorId;
    
    private String comment;
    
    private String payloadJson;
    
    private LocalDateTime actionTime;
}

