package com.masaratx.workflow.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StepActionRequest {
    
    @NotNull(message = "Step instance ID is required")
    private Long stepInstanceId;
    
    @NotBlank(message = "Action code is required")
    private String actionCode;
    
    @NotNull(message = "Actor ID is required")
    private Long actorId;
    
    private String comment;
    
    private String payloadJson; // JSON string
}

