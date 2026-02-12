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
public class TimelineEventResponse {
    
    private Long id;
    
    private String eventType;
    
    private String actionCode;
    
    private Long actorId;
    
    private String message;
    
    private String metadataJson;
    
    private LocalDateTime createdAt;
}

