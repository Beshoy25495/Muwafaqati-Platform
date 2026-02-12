package com.masaratx.filemanagement.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.filemanagement.entity.FileMetadata;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class FileEventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private static final String FILE_EVENTS_TOPIC = "masaratx.file.events";

    public void publishFileUploadedEvent(FileMetadata fileMetadata) {
        try {
            FileEvent event = FileEvent.builder()
                    .eventType("FILE_UPLOADED")
                    .fileId(fileMetadata.getId())
                    .portalId(fileMetadata.getPortalId())
                    .organizationId(fileMetadata.getOrganizationId())
                    .fileName(fileMetadata.getFileName())
                    .originalFileName(fileMetadata.getOriginalFileName())
                    .fileSize(fileMetadata.getFileSize())
                    .contentType(fileMetadata.getContentType())
                    .s3Key(fileMetadata.getS3Key())
                    .uploadedBy(fileMetadata.getUploadedBy())
                    .entityType(fileMetadata.getEntityType())
                    .entityId(fileMetadata.getEntityId())
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            String eventJson = objectMapper.writeValueAsString(event);
            String partitionKey = fileMetadata.getPortalId() + "_" + fileMetadata.getOrganizationId();
            kafkaTemplate.send(FILE_EVENTS_TOPIC, partitionKey, eventJson);
            log.debug("Published file uploaded event: fileId={}", fileMetadata.getId());
        } catch (JsonProcessingException e) {
            log.error("Error serializing file upload event", e);
        }
    }

    public void publishFileDownloadedEvent(FileMetadata fileMetadata, Long userId) {
        try {
            FileEvent event = FileEvent.builder()
                    .eventType("FILE_DOWNLOADED")
                    .fileId(fileMetadata.getId())
                    .portalId(fileMetadata.getPortalId())
                    .organizationId(fileMetadata.getOrganizationId())
                    .fileName(fileMetadata.getFileName())
                    .downloadedBy(userId)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            String eventJson = objectMapper.writeValueAsString(event);
            String partitionKey = fileMetadata.getPortalId() + "_" + fileMetadata.getOrganizationId();
            kafkaTemplate.send(FILE_EVENTS_TOPIC, partitionKey, eventJson);
            log.debug("Published file downloaded event: fileId={}", fileMetadata.getId());
        } catch (JsonProcessingException e) {
            log.error("Error serializing file download event", e);
        }
    }

    public void publishFileDeletedEvent(FileMetadata fileMetadata, Long userId) {
        try {
            FileEvent event = FileEvent.builder()
                    .eventType("FILE_DELETED")
                    .fileId(fileMetadata.getId())
                    .portalId(fileMetadata.getPortalId())
                    .organizationId(fileMetadata.getOrganizationId())
                    .fileName(fileMetadata.getFileName())
                    .s3Key(fileMetadata.getS3Key())
                    .deletedBy(userId)
                    .timestamp(java.time.LocalDateTime.now())
                    .build();

            String eventJson = objectMapper.writeValueAsString(event);
            String partitionKey = fileMetadata.getPortalId() + "_" + fileMetadata.getOrganizationId();
            kafkaTemplate.send(FILE_EVENTS_TOPIC, partitionKey, eventJson);
            log.debug("Published file deleted event: fileId={}", fileMetadata.getId());
        } catch (JsonProcessingException e) {
            log.error("Error serializing file delete event", e);
        }
    }
}

