package com.masaratx.filemanagement.messaging;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileEvent {
    private String eventType; // FILE_UPLOADED, FILE_DOWNLOADED, FILE_DELETED
    private Long fileId;
    private Long portalId;
    private Long organizationId;
    private String fileName;
    private String originalFileName;
    private Long fileSize;
    private String contentType;
    private String s3Key;
    private Long uploadedBy;
    private Long downloadedBy;
    private Long deletedBy;
    private String entityType;
    private Long entityId;
    private LocalDateTime timestamp;
}

