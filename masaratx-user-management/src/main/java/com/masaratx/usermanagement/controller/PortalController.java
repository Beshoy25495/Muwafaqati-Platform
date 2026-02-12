package com.masaratx.usermanagement.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.usermanagement.dto.PortalCreateRequest;
import com.masaratx.usermanagement.dto.PortalResponse;
import com.masaratx.usermanagement.dto.PortalUpdateRequest;
import com.masaratx.usermanagement.service.PortalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Admin Panel Controller for Portal Management
 * Full control to add, disable, remove portals and limit users
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/portals")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')") // Only admins can access portal management
public class PortalController {

    private final PortalService portalService;

    @PostMapping
    public ResponseEntity<BaseResponse<PortalResponse>> createPortal(
            @Valid @RequestBody PortalCreateRequest request) {
        log.info("Admin creating portal with domain: {}", request.getDomain());
        PortalResponse response = portalService.createPortal(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Portal created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<PortalResponse>> getPortalById(@PathVariable Long id) {
        PortalResponse response = portalService.getPortalById(id);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<PortalResponse>>> getAllPortals() {
        List<PortalResponse> response = portalService.getAllPortals();
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/active")
    public ResponseEntity<BaseResponse<List<PortalResponse>>> getActivePortals() {
        List<PortalResponse> response = portalService.getActivePortals();
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<PortalResponse>> updatePortal(
            @PathVariable Long id,
            @Valid @RequestBody PortalUpdateRequest request) {
        log.info("Admin updating portal ID: {}", id);
        PortalResponse response = portalService.updatePortal(id, request);
        return ResponseEntity.ok(BaseResponse.success("Portal updated successfully", response));
    }

    @PutMapping("/{id}/disable")
    public ResponseEntity<BaseResponse<Void>> disablePortal(@PathVariable Long id) {
        log.info("Admin disabling portal ID: {}", id);
        portalService.disablePortal(id);
        return ResponseEntity.ok(BaseResponse.success("Portal disabled successfully", null));
    }

    @PutMapping("/{id}/enable")
    public ResponseEntity<BaseResponse<Void>> enablePortal(@PathVariable Long id) {
        log.info("Admin enabling portal ID: {}", id);
        portalService.enablePortal(id);
        return ResponseEntity.ok(BaseResponse.success("Portal enabled successfully", null));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deletePortal(@PathVariable Long id) {
        log.info("Admin deleting portal ID: {}", id);
        portalService.deletePortal(id);
        return ResponseEntity.ok(BaseResponse.success("Portal deleted successfully", null));
    }

    @PutMapping("/{id}/restore")
    public ResponseEntity<BaseResponse<PortalResponse>> restorePortal(@PathVariable Long id) {
        log.info("Admin restoring portal ID: {}", id);
        portalService.restorePortal(id);
        PortalResponse response = portalService.getPortalById(id);
        return ResponseEntity.ok(BaseResponse.success("Portal restored successfully", response));
    }

    @GetMapping("/deleted")
    public ResponseEntity<BaseResponse<List<PortalResponse>>> getDeletedPortals() {
        List<PortalResponse> response = portalService.getDeletedPortals();
        return ResponseEntity.ok(BaseResponse.success(response));
    }
}

