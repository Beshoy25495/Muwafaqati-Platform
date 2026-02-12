package com.masaratx.usermanagement.dto;

import com.masaratx.infrastructure.tenant.entity.Organization;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationResponse {
    
    private Long id;
    private String name;
    private String code;
    private Long portalId;
    private Organization.OrganizationStatus status;
    private String description;
    private Long currentUserCount;
    private Long currentBranchCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;
    private LocalDateTime deletedAt;
}

