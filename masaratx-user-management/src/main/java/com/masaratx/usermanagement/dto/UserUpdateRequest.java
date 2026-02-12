package com.masaratx.usermanagement.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequest {
    private String firstName;
    private String lastName;

    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    private Set<Long> roleIds; // Multiple role IDs (optional - if provided, replaces existing roles)
    private Boolean isActive;
}

