package com.masaratx.audit.service;

import com.masaratx.audit.config.AuditProperties;
import com.masaratx.audit.dto.AuditLogRequest;
import com.masaratx.audit.dto.AuditLogResponse;
import com.masaratx.audit.dto.AuditLogSearchRequest;
import com.masaratx.audit.entity.AuditLog;
import com.masaratx.audit.mapper.AuditLogMapper;
import com.masaratx.audit.repository.AuditLogRepository;
import com.masaratx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.Predicate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service for audit logging operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditService {
    
    private final AuditLogRepository auditLogRepository;
    private final AuditLogMapper auditLogMapper;
    private final AuditProperties auditProperties;
    
    /**
     * Log an audit entry (synchronous)
     */
    @Transactional
    public AuditLogResponse log(AuditLogRequest request) {
        if (!auditProperties.isEnabled()) {
            log.debug("Audit logging is disabled, skipping audit log");
            return null;
        }
        
        try {
            // Generate correlation ID if not provided
            if (request.getCorrelationId() == null) {
                request.setCorrelationId(UUID.randomUUID().toString());
            }
            
            AuditLog auditLog = auditLogMapper.toEntity(request);
            auditLog = auditLogRepository.save(auditLog);
            log.debug("Audit log saved with ID: {}", auditLog.getId());
            return auditLogMapper.toResponse(auditLog);
        } catch (Exception e) {
            log.error("Error saving audit log", e);
            // Don't throw exception to avoid breaking the main flow
            return null;
        }
    }
    
    /**
     * Log an audit entry asynchronously
     */
    @Async("auditTaskExecutor")
    @Transactional
    public void logAsync(AuditLogRequest request) {
        if (!auditProperties.isEnabled()) {
            log.debug("Audit logging is disabled, skipping audit log");
            return;
        }
        
        try {
            // Generate correlation ID if not provided
            if (request.getCorrelationId() == null) {
                request.setCorrelationId(UUID.randomUUID().toString());
            }
            
            AuditLog auditLog = auditLogMapper.toEntity(request);
            auditLogRepository.save(auditLog);
            log.debug("Audit log saved asynchronously with ID: {}", auditLog.getId());
        } catch (Exception e) {
            log.error("Error saving audit log asynchronously", e);
            // Don't throw exception to avoid breaking the main flow
        }
    }
    
    /**
     * Get audit log by ID
     */
    @Transactional(readOnly = true)
    public AuditLogResponse getById(Long id) {
        AuditLog auditLog = auditLogRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Audit log not found", HttpStatus.NOT_FOUND));
        return auditLogMapper.toResponse(auditLog);
    }
    
    /**
     * Search audit logs with filters
     */
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> search(AuditLogSearchRequest searchRequest) {
        Specification<AuditLog> spec = buildSpecification(searchRequest);
        
        // Build pageable
        int page = searchRequest.getPage() != null && searchRequest.getPage() >= 0 
                ? searchRequest.getPage() : 0;
        int size = searchRequest.getSize() != null && searchRequest.getSize() > 0 
                ? searchRequest.getSize() : 20;
        
        Sort sort = buildSort(searchRequest);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<AuditLog> auditLogs = auditLogRepository.findAll(spec, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }
    
    /**
     * Get audit logs by branch ID
     */
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getByBranchId(Long branchId, Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findByBranchId(branchId, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }
    
    /**
     * Get audit logs by user ID
     */
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getByUserId(Long userId, Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findByUserId(userId, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }
    
    /**
     * Get audit logs by correlation ID
     */
    @Transactional(readOnly = true)
    public Page<AuditLogResponse> getByCorrelationId(String correlationId, Pageable pageable) {
        Page<AuditLog> auditLogs = auditLogRepository.findByCorrelationId(correlationId, pageable);
        return auditLogs.map(auditLogMapper::toResponse);
    }
    
    /**
     * Build JPA Specification from search request
     */
    private Specification<AuditLog> buildSpecification(AuditLogSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (request.getBranchId() != null) {
                predicates.add(cb.equal(root.get("branchId"), request.getBranchId()));
            }
            
            if (request.getUserId() != null) {
                predicates.add(cb.equal(root.get("userId"), request.getUserId()));
            }
            
            if (request.getActionType() != null) {
                predicates.add(cb.equal(root.get("actionType"), request.getActionType()));
            }
            
            if (request.getEntityType() != null) {
                predicates.add(cb.equal(root.get("entityType"), request.getEntityType()));
            }
            
            if (request.getEntityId() != null) {
                predicates.add(cb.equal(root.get("entityId"), request.getEntityId()));
            }
            
            if (request.getHttpMethod() != null) {
                predicates.add(cb.equal(root.get("httpMethod"), request.getHttpMethod()));
            }
            
            if (request.getRequestPath() != null) {
                predicates.add(cb.like(cb.lower(root.get("requestPath")), 
                        "%" + request.getRequestPath().toLowerCase() + "%"));
            }
            
            if (request.getResponseStatus() != null) {
                predicates.add(cb.equal(root.get("responseStatus"), request.getResponseStatus()));
            }
            
            if (request.getIpAddress() != null) {
                predicates.add(cb.equal(root.get("ipAddress"), request.getIpAddress()));
            }
            
            if (request.getDeviceType() != null) {
                predicates.add(cb.equal(root.get("deviceType"), request.getDeviceType()));
            }
            
            if (request.getCorrelationId() != null) {
                predicates.add(cb.equal(root.get("correlationId"), request.getCorrelationId()));
            }
            
            if (request.getSessionId() != null) {
                predicates.add(cb.equal(root.get("sessionId"), request.getSessionId()));
            }
            
            if (request.getStartDate() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), request.getStartDate()));
            }
            
            if (request.getEndDate() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), request.getEndDate()));
            }
            
            if (request.getHasError() != null && request.getHasError()) {
                predicates.add(cb.isNotNull(root.get("errorMessage")));
            }
            
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
    
    /**
     * Build Sort from search request
     */
    private Sort buildSort(AuditLogSearchRequest request) {
        String sortBy = request.getSortBy() != null ? request.getSortBy() : "createdAt";
        String sortDirection = request.getSortDirection() != null 
                ? request.getSortDirection() : "DESC";
        
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDirection) 
                ? Sort.Direction.ASC : Sort.Direction.DESC;
        
        return Sort.by(direction, sortBy);
    }
}

