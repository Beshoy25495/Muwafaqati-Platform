package com.masaratx.filemanagement.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadRequest {
    
    private String entityType; // e.g., "WORKFLOW", "REQUEST", "USER"
    
    private Long entityId; // ID of the related entity
    
    @Size(max = 500)
    private String description;
    
    private String[] tags;
    
    private Boolean isPublic; // Default: false
}

