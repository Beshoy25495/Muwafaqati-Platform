package com.masaratx.audit.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditEvent {
    private String eventId;
    private String tenantId; // portalId_organizationId
    private Long portalId;
    private Long organizationId;
    private String userId;
    private String eventType;
    private String entityType;
    private String entityId;
    private String action;
    private Map<String, Object> details;
    private LocalDateTime timestamp;
    private String ipAddress;
    private String userAgent;
}

