package com.masaratx.audit.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private static final String AUDIT_TOPIC = "masaratx.audit.events";

    public void publishAuditEvent(AuditEvent event) {
        try {
            String eventJson = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(AUDIT_TOPIC, event.getTenantId(), eventJson);
            log.debug("Published audit event: {}", event);
        } catch (JsonProcessingException e) {
            log.error("Error serializing audit event", e);
        }
    }
}

