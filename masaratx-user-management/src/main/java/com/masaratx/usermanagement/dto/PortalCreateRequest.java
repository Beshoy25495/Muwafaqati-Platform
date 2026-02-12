package com.masaratx.usermanagement.dto;

import com.masaratx.infrastructure.tenant.entity.Portal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class PortalCreateRequest {
    
    @NotBlank(message = "Portal name is required")
    private String name;
    
    @NotBlank(message = "Domain is required")
    private String domain;
    
    @NotNull(message = "Subscription tier is required")
    private Portal.SubscriptionTier subscriptionTier;
    
    @Positive(message = "Max users must be positive")
    private Integer maxUsers;
    
    private LocalDateTime subscriptionStart;
    
    private LocalDateTime subscriptionEnd;
}

