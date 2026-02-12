package com.masaratx.audit.controller;

import com.masaratx.audit.dto.AuditLogResponse;
import com.masaratx.audit.dto.AuditLogSearchRequest;
import com.masaratx.audit.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for audit log operations
 */
@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {
    
    private final AuditService auditService;
    
    /**
     * Get audit log by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<AuditLogResponse> getById(@PathVariable Long id) {
        AuditLogResponse response = auditService.getById(id);
        return ResponseEntity.ok(response);
    }
    
    /**
     * Search audit logs
     */
    @PostMapping("/search")
    public ResponseEntity<Page<AuditLogResponse>> search(
            @RequestBody AuditLogSearchRequest searchRequest,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        if (searchRequest.getPage() == null) {
            searchRequest.setPage(page);
        }
        if (searchRequest.getSize() == null) {
            searchRequest.setSize(size);
        }
        
        Page<AuditLogResponse> results = auditService.search(searchRequest);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Get audit logs by branch ID
     */
    @GetMapping("/branch/{branchId}")
    public ResponseEntity<Page<AuditLogResponse>> getByBranchId(
            @PathVariable Long branchId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLogResponse> results = auditService.getByBranchId(branchId, pageable);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Get audit logs by user ID
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Page<AuditLogResponse>> getByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLogResponse> results = auditService.getByUserId(userId, pageable);
        return ResponseEntity.ok(results);
    }
    
    /**
     * Get audit logs by correlation ID
     */
    @GetMapping("/correlation/{correlationId}")
    public ResponseEntity<Page<AuditLogResponse>> getByCorrelationId(
            @PathVariable String correlationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<AuditLogResponse> results = auditService.getByCorrelationId(correlationId, pageable);
        return ResponseEntity.ok(results);
    }
}

