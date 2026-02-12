package com.masaratx.usermanagement.dto;

import com.masaratx.infrastructure.tenant.entity.Portal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PortalResponse {
    
    private Long id;
    private String name;
    private String domain;
    private Portal.SubscriptionTier subscriptionTier;
    private Boolean isActive;
    private Integer maxUsers;
    private Long currentUserCount;
    private LocalDateTime subscriptionStart;
    private LocalDateTime subscriptionEnd;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
}

