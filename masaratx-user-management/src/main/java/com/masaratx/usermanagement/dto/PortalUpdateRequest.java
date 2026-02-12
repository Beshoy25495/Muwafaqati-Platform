package com.masaratx.usermanagement.dto;

import com.masaratx.infrastructure.tenant.entity.Portal;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortalUpdateRequest {
    
    private String name;
    
    private String domain;
    
    private Portal.SubscriptionTier subscriptionTier;
    
    @Positive(message = "Max users must be positive")
    private Integer maxUsers;
    
    private Boolean isActive;
    
    private LocalDateTime subscriptionStart;
    
    private LocalDateTime subscriptionEnd;
}

