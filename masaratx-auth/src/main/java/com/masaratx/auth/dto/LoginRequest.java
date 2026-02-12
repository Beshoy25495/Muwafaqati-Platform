package com.masaratx.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    
    @NotBlank(message = "Username or email is required")
    private String usernameOrEmail; // Can be username or email

    @NotBlank(message = "Password is required")
    private String password;

    private Long portalId; // Optional: can be determined from domain
    private Long organizationId; // Required for multi-tenant
}

