package com.masaratx.audit.messaging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventProcessor {

    public void processAuditEvent(AuditEvent event) {
        // Process and store audit event
        // This will be implemented based on your audit storage requirements
        log.info("Processing audit event: {} for tenant: {}", event.getEventType(), event.getTenantId());
        // TODO: Store in Elasticsearch or database
    }
}

