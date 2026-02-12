package com.masaratx.usermanagement.dto;

import com.masaratx.infrastructure.tenant.entity.Organization;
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
public class OrganizationCreateRequest {
    
    @NotBlank(message = "Organization name is required")
    private String name;
    
    @NotBlank(message = "Organization code is required")
    private String code;
    
    @NotNull(message = "Portal ID is required")
    private Long portalId;
    
    private Organization.OrganizationStatus status;
    
    private String description;
}

