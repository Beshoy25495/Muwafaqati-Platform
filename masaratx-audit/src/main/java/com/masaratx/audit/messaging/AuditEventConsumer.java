package com.masaratx.audit.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventConsumer {

    private final ObjectMapper objectMapper;
    private final AuditEventProcessor auditEventProcessor;

    @KafkaListener(topics = "masaratx.audit.events", groupId = "masaratx-audit-group")
    public void consumeAuditEvent(String message) {
        try {
            AuditEvent event = objectMapper.readValue(message, AuditEvent.class);
            log.debug("Received audit event: {}", event);
            auditEventProcessor.processAuditEvent(event);
        } catch (Exception e) {
            log.error("Error processing audit event", e);
        }
    }
}

