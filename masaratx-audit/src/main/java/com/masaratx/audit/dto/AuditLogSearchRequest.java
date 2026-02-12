package com.masaratx.audit.dto;

import com.masaratx.audit.entity.AuditLog.ActionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for searching audit logs
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogSearchRequest {
    
    private Long branchId;
    
    private Long userId;
    
    private ActionType actionType;
    
    private String entityType;
    
    private Long entityId;
    
    private String httpMethod;
    
    private String requestPath;
    
    private Integer responseStatus;
    
    private String ipAddress;
    
    private String deviceType;
    
    private String correlationId;
    
    private String sessionId;
    
    private LocalDateTime startDate;
    
    private LocalDateTime endDate;
    
    private Boolean hasError;
    
    private Integer page;
    
    private Integer size;
    
    private String sortBy;
    
    private String sortDirection;
}

