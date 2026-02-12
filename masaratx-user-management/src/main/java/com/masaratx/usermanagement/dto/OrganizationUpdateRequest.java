package com.masaratx.usermanagement.dto;

import com.masaratx.infrastructure.tenant.entity.Organization;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrganizationUpdateRequest {
    
    private String name;
    
    private String code;
    
    private Long portalId;
    
    private Organization.OrganizationStatus status;
    
    private String description;
}

