package com.masaratx.auth.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfo {
    private Long id;
    private String username;
    private String email;
    
    @JsonProperty("firstName")
    private String firstName;
    
    @JsonProperty("lastName")
    private String lastName;
    
    @JsonProperty("branchId")
    private Long branchId;
    
    @JsonProperty("portalId")
    private Long portalId;
    
    @JsonProperty("organizationId")
    private Long organizationId;
    
    @JsonProperty("organizationName")
    private String organizationName;
    
    private String roles; // Comma-separated roles
    
    @JsonProperty("passwordHash")
    private String passwordHash; // Password hash for authentication
}

