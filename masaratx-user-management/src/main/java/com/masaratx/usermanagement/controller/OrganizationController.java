package com.masaratx.usermanagement.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.usermanagement.dto.OrganizationCreateRequest;
import com.masaratx.usermanagement.dto.OrganizationResponse;
import com.masaratx.usermanagement.dto.OrganizationUpdateRequest;
import com.masaratx.usermanagement.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin Panel Controller for Organization Management
 * Full control to add, update, disable, remove organizations
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/organizations")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") // Only admins can access organization management
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    public ResponseEntity<BaseResponse<OrganizationResponse>> createOrganization(
            @Valid @RequestBody OrganizationCreateRequest request) {
        log.info("Admin creating organization with name: {}", request.getName());
        OrganizationResponse response = organizationService.createOrganization(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Organization created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<OrganizationResponse>> getOrganizationById(@PathVariable Long id) {
        OrganizationResponse response = organizationService.getOrganizationById(id);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<OrganizationResponse>>> getAllOrganizations() {
        List<OrganizationResponse> response = organizationService.getAllOrganizations();
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/active")
    public ResponseEntity<BaseResponse<List<OrganizationResponse>>> getActiveOrganizations() {
        List<OrganizationResponse> response = organizationService.getActiveOrganizations();
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/portal/{portalId}")
    public ResponseEntity<BaseResponse<List<OrganizationResponse>>> getOrganizationsByPortal(
            @PathVariable Long portalId) {
        List<OrganizationResponse> response = organizationService.getOrganizationsByPortal(portalId);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<OrganizationResponse>> updateOrganization(
            @PathVariable Long id,
            @Valid @RequestBody OrganizationUpdateRequest request) {
        log.info("Admin updating organization ID: {}", id);
        OrganizationResponse response = organizationService.updateOrganization(id, request);
        return ResponseEntity.ok(BaseResponse.success("Organization updated successfully", response));
    }

    @PutMapping("/{id}/deactivate")
    public ResponseEntity<BaseResponse<Void>> deactivateOrganization(@PathVariable Long id) {
        log.info("Admin deactivating organization ID: {}", id);
        organizationService.deactivateOrganization(id);
        return ResponseEntity.ok(BaseResponse.success("Organization deactivated successfully", null));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<BaseResponse<Void>> activateOrganization(@PathVariable Long id) {
        log.info("Admin activating organization ID: {}", id);
        organizationService.activateOrganization(id);
        return ResponseEntity.ok(BaseResponse.success("Organization activated successfully", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteOrganization(@PathVariable Long id) {
        log.info("Admin deleting organization ID: {}", id);
        organizationService.deleteOrganization(id);
        return ResponseEntity.ok(BaseResponse.success("Organization deleted successfully", null));
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<BaseResponse<OrganizationResponse>> restoreOrganization(@PathVariable Long id) {
        log.info("Admin restoring organization ID: {}", id);
        organizationService.restoreOrganization(id);
        OrganizationResponse response = organizationService.getOrganizationById(id);
        return ResponseEntity.ok(BaseResponse.success("Organization restored successfully", response));
    }

    @GetMapping("/deleted")
    public ResponseEntity<BaseResponse<List<OrganizationResponse>>> getDeletedOrganizations() {
        List<OrganizationResponse> response = organizationService.getDeletedOrganizations();
        return ResponseEntity.ok(BaseResponse.success(response));
    }
}

