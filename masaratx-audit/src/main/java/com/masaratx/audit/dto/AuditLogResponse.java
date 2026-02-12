package com.masaratx.audit.dto;

import com.masaratx.audit.entity.AuditLog.ActionType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * DTO for audit log responses
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLogResponse {
    
    private Long id;
    
    private Long branchId;
    
    private Long userId;
    
    private ActionType actionType;
    
    private String entityType;
    
    private Long entityId;
    
    private String httpMethod;
    
    private String requestUrl;
    
    private String requestPath;
    
    private String requestQueryString;
    
    private String requestBody;
    
    private Map<String, String> requestHeaders;
    
    private Integer responseStatus;
    
    private String responseBody;
    
    private Map<String, String> responseHeaders;
    
    private String ipAddress;
    
    private String userAgent;
    
    private String deviceType;
    
    private String deviceName;
    
    private String sessionId;
    
    private String correlationId;
    
    private Long durationMs;
    
    private String errorMessage;
    
    private String errorStackTrace;
    
    private Map<String, Object> details;
    
    private LocalDateTime createdAt;
}

