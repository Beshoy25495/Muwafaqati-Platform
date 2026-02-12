package com.masaratx.usermanagement.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.usermanagement.dto.UserCreateRequest;
import com.masaratx.usermanagement.dto.UserResponse;
import com.masaratx.usermanagement.dto.UserUpdateRequest;
import com.masaratx.usermanagement.service.UserService;
import com.masaratx.usermanagement.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final OrganizationService organizationService;

    @PostMapping
    public ResponseEntity<BaseResponse<UserResponse>> createUser(
            @Valid @RequestBody UserCreateRequest request,
            @RequestHeader("X-Organization-Id") Long organizationId,
            @RequestHeader(value = "X-Branch-Id", required = false) Long branchId) {
        log.info("Creating user for organization: {}, branch: {}", organizationId, branchId);
        UserResponse response = userService.createUser(request, organizationId, branchId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("User created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<UserResponse>> getUserById(
            @PathVariable Long id,
            @RequestHeader("X-Organization-Id") Long organizationId) {
        UserResponse response = userService.getUserById(id, organizationId);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<UserResponse>>> getUsersByOrganization(
            @RequestHeader("X-Organization-Id") Long organizationId) {
        List<UserResponse> response = userService.getUsersByOrganization(organizationId);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<BaseResponse<List<UserResponse>>> getUsersByBranch(
            @PathVariable Long branchId) {
        List<UserResponse> response = userService.getUsersByBranch(branchId);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/by-email-user")
    public ResponseEntity<BaseResponse<UserInfo>> getUserByEmailOrUseName(
            @RequestParam String emailOrUserName,
            @RequestHeader(value = "X-Organization-Id", required = false) Long organizationId) {
        log.info("getUserByEmailOrUseName called with emailOrUserName: {}, organizationId: {}", emailOrUserName, organizationId);
        
        // Support both email and username lookup
        var user = organizationId != null
                ? userService.findByEmailOrUsernameAndOrganizationId(emailOrUserName, organizationId)
                : userService.findByUsernameOrEmail(emailOrUserName); // Changed to support username or email

        if (user.isEmpty()) {
            log.error("User not found with emailOrUserName: {}, organizationId: {}", emailOrUserName, organizationId);
            throw new RuntimeException("User not found with identifier: " + emailOrUserName);
        }
        
        var foundUser = user.get();
        log.info("User found - ID: {}, Username: {}, Email: {}, OrganizationId: {}", 
                foundUser.getId(), foundUser.getUsername(), foundUser.getEmail(), foundUser.getOrganizationId());

        // Get role codes as comma-separated string
        String roles = foundUser.getRoles().stream()
                .map(role -> role.getCode())
                .collect(java.util.stream.Collectors.joining(", "));

        // Get organization name if available
        String organizationName = null;
        try {
            var org = organizationService.getOrganizationById(foundUser.getOrganizationId());
            organizationName = org.getName();
        } catch (Exception e) {
            log.warn("Could not fetch organization name: {}", e.getMessage());
        }

        // Get password hash and ensure no whitespace issues
        String passwordHash = foundUser.getPasswordHash();
        if (passwordHash != null) {
            passwordHash = passwordHash.trim();
        }
        
        log.debug("Returning user info - ID: {}, Username: {}, Password hash length: {}", 
                foundUser.getId(), foundUser.getUsername(), 
                passwordHash != null ? passwordHash.length() : 0);
        
        UserInfo info = new UserInfo(
                foundUser.getId(),
                foundUser.getUsername(),
                foundUser.getEmail(),
                foundUser.getFirstName(),
                foundUser.getLastName(),
                foundUser.getBranchId(),
                foundUser.getPortalId(),
                foundUser.getOrganizationId(),
                organizationName,
                roles,
                passwordHash); // Include password hash for authentication (trimmed)
        return ResponseEntity.ok(BaseResponse.success(info));
    }

    public static class UserInfo {
        private final Long id;
        private final String username;
        private final String email;
        private final String firstName;
        private final String lastName;
        private final Long branchId;
        private final Long portalId;
        private final Long organizationId;
        private final String organizationName;
        private final String roles; // Changed from role to roles (comma-separated)
        private final String passwordHash; // Password hash for authentication

        public UserInfo(Long id, String username, String email, String firstName, String lastName,
                       Long branchId, Long portalId, Long organizationId, String organizationName,
                       String roles, String passwordHash) {
            this.id = id;
            this.username = username;
            this.email = email;
            this.firstName = firstName;
            this.lastName = lastName;
            this.branchId = branchId;
            this.portalId = portalId;
            this.organizationId = organizationId;
            this.organizationName = organizationName;
            this.roles = roles;
            this.passwordHash = passwordHash;
        }

        public Long getId() {
            return id;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        public String getFirstName() {
            return firstName;
        }

        public String getLastName() {
            return lastName;
        }

        public Long getBranchId() {
            return branchId;
        }

        public Long getPortalId() {
            return portalId;
        }

        public Long getOrganizationId() {
            return organizationId;
        }

        public String getOrganizationName() {
            return organizationName;
        }

        public String getRoles() {
            return roles;
        }

        public String getPasswordHash() {
            return passwordHash;
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request,
            @RequestHeader("X-Organization-Id") Long organizationId) {
        log.info("Updating user ID: {} for organization: {}", id, organizationId);
        UserResponse response = userService.updateUser(id, request, organizationId);
        return ResponseEntity.ok(BaseResponse.success("User updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteUser(
            @PathVariable Long id,
            @RequestHeader("X-Organization-Id") Long organizationId,
            @RequestHeader(value = "X-User-Id", required = false) Long deletedBy) {
        log.info("Soft deleting user ID: {} for organization: {}", id, organizationId);
        // If deletedBy is not provided, use a default or get from security context
        Long userId = deletedBy != null ? deletedBy : 0L; // TODO: Get from security context
        userService.deleteUser(id, organizationId, userId);
        return ResponseEntity.ok(BaseResponse.success("User deleted successfully", null));
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<BaseResponse<UserResponse>> restoreUser(
            @PathVariable Long id,
            @RequestHeader("X-Organization-Id") Long organizationId) {
        log.info("Restoring user ID: {} for organization: {}", id, organizationId);
        userService.restoreUser(id, organizationId);
        UserResponse response = userService.getUserById(id, organizationId);
        return ResponseEntity.ok(BaseResponse.success("User restored successfully", response));
    }

    @GetMapping("/deleted")
    public ResponseEntity<BaseResponse<List<UserResponse>>> getDeletedUsers(
            @RequestHeader("X-Organization-Id") Long organizationId) {
        List<UserResponse> response = userService.getDeletedUsers(organizationId);
        return ResponseEntity.ok(BaseResponse.success(response));
    }
}

