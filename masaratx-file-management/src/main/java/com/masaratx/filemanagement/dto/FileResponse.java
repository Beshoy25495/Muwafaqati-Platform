package com.masaratx.filemanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileResponse {
    
    private Long id;
    private String fileName;
    private String originalFileName;
    private Long fileSize;
    private String contentType;
    private String fileExtension;
    private String entityType;
    private Long entityId;
    private String[] tags;
    private String description;
    private Boolean isPublic;
    private Integer downloadCount;
    private String uploadStatus;
    private LocalDateTime createdAt;
}

