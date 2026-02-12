package com.masaratx.workflow.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.common.exception.BusinessException;
import com.masaratx.workflow.entity.Attachment;
import com.masaratx.workflow.entity.StepInstance;
import com.masaratx.workflow.entity.WorkflowStepDef;
import com.masaratx.workflow.repository.AttachmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for validating attachments against step requirements.
 * 
 * Functionality: Validates that attachments meet the requirements defined in step definitions.
 * When: Called before step completion to ensure all required attachments are present and valid.
 * Where: Used by StepInstanceService before allowing step completion.
 * How: Checks attachment requirements from stepDef.attachmentsJson and validates against actual attachments.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AttachmentValidationService {
    
    private final AttachmentRepository attachmentRepository;
    private final ObjectMapper objectMapper;
    
    /**
     * Validates attachments for a step instance against step definition requirements.
     * 
     * @param stepInstance The step instance to validate attachments for
     * @throws BusinessException if validation fails
     */
    @Transactional(readOnly = true)
    public void validateAttachments(StepInstance stepInstance) {
        log.info("Validating attachments for step instance: {}", stepInstance.getId());
        
        WorkflowStepDef stepDef = stepInstance.getStepDef();
        String attachmentsJson = stepDef.getAttachmentsJson();
        
        // If no attachment requirements defined, skip validation
        if (attachmentsJson == null || attachmentsJson.trim().isEmpty()) {
            log.debug("No attachment requirements defined for step: {}", stepDef.getStepCode());
            return;
        }
        
        try {
            // Parse attachment requirements from JSON
            AttachmentRequirements requirements = parseAttachmentRequirements(attachmentsJson);
            
            // Get actual attachments for this step
            List<Attachment> actualAttachments = attachmentRepository.findByStepInstance(stepInstance);
            
            // Validate required attachments
            validateRequiredAttachments(requirements, actualAttachments);
            
            // Validate file type restrictions
            validateFileTypes(requirements, actualAttachments);
            
            // Validate file size restrictions
            validateFileSizes(requirements, actualAttachments);
            
            // Validate file count limits
            validateFileCounts(requirements, actualAttachments);
            
            log.info("Attachment validation passed for step instance: {}", stepInstance.getId());
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error validating attachments for step instance: {}", stepInstance.getId(), e);
            throw new BusinessException("Failed to validate attachments: " + e.getMessage(), 
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Parses attachment requirements from JSON configuration.
     */
    private AttachmentRequirements parseAttachmentRequirements(String attachmentsJson) {
        try {
            Map<String, Object> config = objectMapper.readValue(attachmentsJson, 
                    new TypeReference<Map<String, Object>>() {});
            
            AttachmentRequirements requirements = new AttachmentRequirements();
            
            // Parse required attachments
            if (config.containsKey("required")) {
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> required = (List<Map<String, Object>>) config.get("required");
                requirements.required = required.stream()
                        .map(this::parseRequiredAttachment)
                        .collect(Collectors.toList());
            }
            
            // Parse allowed file types
            if (config.containsKey("allowedTypes")) {
                @SuppressWarnings("unchecked")
                List<String> allowedTypes = (List<String>) config.get("allowedTypes");
                requirements.allowedTypes = new HashSet<>(allowedTypes);
            }
            
            // Parse file size limits
            if (config.containsKey("maxFileSize")) {
                requirements.maxFileSize = ((Number) config.get("maxFileSize")).longValue();
            }
            
            if (config.containsKey("minFileSize")) {
                requirements.minFileSize = ((Number) config.get("minFileSize")).longValue();
            }
            
            // Parse file count limits
            if (config.containsKey("minFiles")) {
                requirements.minFiles = ((Number) config.get("minFiles")).intValue();
            }
            
            if (config.containsKey("maxFiles")) {
                requirements.maxFiles = ((Number) config.get("maxFiles")).intValue();
            }
            
            return requirements;
            
        } catch (Exception e) {
            log.error("Error parsing attachment requirements JSON", e);
            throw new BusinessException("Invalid attachment requirements configuration", 
                    HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Parses a single required attachment definition.
     */
    private RequiredAttachment parseRequiredAttachment(Map<String, Object> map) {
        RequiredAttachment req = new RequiredAttachment();
        req.name = (String) map.get("name");
        req.description = (String) map.get("description");
        
        if (map.containsKey("allowedTypes")) {
            @SuppressWarnings("unchecked")
            List<String> types = (List<String>) map.get("allowedTypes");
            req.allowedTypes = new HashSet<>(types);
        }
        
        if (map.containsKey("maxSize")) {
            req.maxSize = ((Number) map.get("maxSize")).longValue();
        }
        
        if (map.containsKey("mandatory")) {
            req.mandatory = (Boolean) map.get("mandatory");
        } else {
            req.mandatory = true; // Default to mandatory
        }
        
        return req;
    }
    
    /**
     * Validates that all required attachments are present.
     */
    private void validateRequiredAttachments(AttachmentRequirements requirements, 
                                            List<Attachment> actualAttachments) {
        if (requirements.required == null || requirements.required.isEmpty()) {
            return;
        }
        
        Set<String> actualFilenames = actualAttachments.stream()
                .map(Attachment::getFilename)
                .collect(Collectors.toSet());
        
        List<String> missingAttachments = new ArrayList<>();
        
        for (RequiredAttachment required : requirements.required) {
            if (required.mandatory) {
                // Check if any attachment matches the required name pattern
                boolean found = actualAttachments.stream()
                        .anyMatch(att -> matchesRequiredName(att.getFilename(), required.name));
                
                if (!found) {
                    missingAttachments.add(required.name);
                }
            }
        }
        
        if (!missingAttachments.isEmpty()) {
            throw new BusinessException(
                    String.format("Missing required attachments: %s", String.join(", ", missingAttachments)),
                    HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Checks if a filename matches a required name pattern (supports wildcards).
     */
    private boolean matchesRequiredName(String filename, String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            return true; // No specific name requirement
        }
        
        // Simple pattern matching (supports * wildcard)
        if (pattern.contains("*")) {
            String regex = pattern.replace("*", ".*");
            return filename.matches(regex);
        }
        
        return filename.equalsIgnoreCase(pattern);
    }
    
    /**
     * Validates file types against allowed types.
     */
    private void validateFileTypes(AttachmentRequirements requirements, 
                                  List<Attachment> actualAttachments) {
        if (requirements.allowedTypes == null || requirements.allowedTypes.isEmpty()) {
            return; // No type restrictions
        }
        
        List<String> invalidFiles = new ArrayList<>();
        
        for (Attachment attachment : actualAttachments) {
            String contentType = attachment.getContentType();
            String extension = getFileExtension(attachment.getFilename());
            
            boolean isValid = false;
            
            // Check by content type
            if (contentType != null) {
                isValid = requirements.allowedTypes.stream()
                        .anyMatch(type -> contentType.toLowerCase().contains(type.toLowerCase()));
            }
            
            // Also check by file extension
            if (!isValid && extension != null) {
                isValid = requirements.allowedTypes.stream()
                        .anyMatch(type -> extension.equalsIgnoreCase(type.replace(".", "")));
            }
            
            if (!isValid) {
                invalidFiles.add(attachment.getFilename());
            }
        }
        
        if (!invalidFiles.isEmpty()) {
            throw new BusinessException(
                    String.format("Invalid file types for attachments: %s. Allowed types: %s",
                            String.join(", ", invalidFiles),
                            String.join(", ", requirements.allowedTypes)),
                    HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Validates file sizes against size limits.
     */
    private void validateFileSizes(AttachmentRequirements requirements, 
                                  List<Attachment> actualAttachments) {
        List<String> invalidFiles = new ArrayList<>();
        
        for (Attachment attachment : actualAttachments) {
            Long fileSize = attachment.getSize();
            if (fileSize == null) {
                continue;
            }
            
            // Check max file size
            if (requirements.maxFileSize != null && fileSize > requirements.maxFileSize) {
                invalidFiles.add(String.format("%s (size: %d bytes, max: %d bytes)",
                        attachment.getFilename(), fileSize, requirements.maxFileSize));
            }
            
            // Check min file size
            if (requirements.minFileSize != null && fileSize < requirements.minFileSize) {
                invalidFiles.add(String.format("%s (size: %d bytes, min: %d bytes)",
                        attachment.getFilename(), fileSize, requirements.minFileSize));
            }
        }
        
        if (!invalidFiles.isEmpty()) {
            throw new BusinessException(
                    String.format("File size validation failed: %s", String.join(", ", invalidFiles)),
                    HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Validates file count against limits.
     */
    private void validateFileCounts(AttachmentRequirements requirements, 
                                   List<Attachment> actualAttachments) {
        int actualCount = actualAttachments.size();
        
        if (requirements.minFiles != null && actualCount < requirements.minFiles) {
            throw new BusinessException(
                    String.format("Insufficient attachments: %d provided, minimum %d required",
                            actualCount, requirements.minFiles),
                    HttpStatus.BAD_REQUEST);
        }
        
        if (requirements.maxFiles != null && actualCount > requirements.maxFiles) {
            throw new BusinessException(
                    String.format("Too many attachments: %d provided, maximum %d allowed",
                            actualCount, requirements.maxFiles),
                    HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Extracts file extension from filename.
     */
    private String getFileExtension(String filename) {
        if (filename == null) {
            return null;
        }
        
        int lastDot = filename.lastIndexOf('.');
        if (lastDot > 0 && lastDot < filename.length() - 1) {
            return filename.substring(lastDot + 1);
        }
        
        return null;
    }
    
    /**
     * Internal class to hold attachment requirements.
     */
    private static class AttachmentRequirements {
        List<RequiredAttachment> required;
        Set<String> allowedTypes;
        Long maxFileSize;
        Long minFileSize;
        Integer minFiles;
        Integer maxFiles;
    }
    
    /**
     * Internal class to hold required attachment definition.
     */
    private static class RequiredAttachment {
        String name;
        String description;
        Set<String> allowedTypes;
        Long maxSize;
        Boolean mandatory;
    }
}

