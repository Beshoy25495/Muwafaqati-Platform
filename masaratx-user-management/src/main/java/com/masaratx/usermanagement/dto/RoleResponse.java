package com.masaratx.usermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {
    private Long id;
    private Long organizationId;
    private String code;
    private String name;
    private String description;
    private Boolean isActive;
    private Set<PrivilegeResponse> privileges;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

