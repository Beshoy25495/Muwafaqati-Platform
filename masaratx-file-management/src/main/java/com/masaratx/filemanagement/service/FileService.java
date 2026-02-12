package com.masaratx.filemanagement.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.filemanagement.dto.FileResponse;
import com.masaratx.filemanagement.dto.FileUploadRequest;
import com.masaratx.filemanagement.entity.FileMetadata;
import com.masaratx.filemanagement.messaging.FileEventPublisher;
import com.masaratx.filemanagement.repository.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {

    private final FileMetadataRepository fileMetadataRepository;
    private final FileValidationService fileValidationService;
    private final StorageServiceFactory storageServiceFactory;
    private final FileEventPublisher fileEventPublisher;

    @Transactional
    public FileResponse uploadFile(MultipartFile file, FileUploadRequest request, 
                                   Long portalId, Long organizationId, Long userId) {
        // Validate file
        fileValidationService.validateFile(file);

        // Generate unique filename
        String originalFileName = file.getOriginalFilename();
        String fileExtension = extractExtension(originalFileName);
        String uniqueFileName = generateUniqueFileName(fileExtension);
        
        // Get storage service
        FileStorageService storageService = storageServiceFactory.getStorageService();
        
        // Upload to storage
        String storagePath;
        String s3Bucket = null;
        String s3Key = null;
        
        try {
            if ("s3".equalsIgnoreCase(storageService.getStorageType())) {
                S3FileService s3Service = storageServiceFactory.getS3FileService();
                storagePath = storageService.uploadFile(
                    portalId, organizationId, uniqueFileName,
                    file.getInputStream(), file.getSize(), file.getContentType()
                );
                s3Bucket = s3Service.getBucketName();
                s3Key = storagePath;
            } else {
                storagePath = storageService.uploadFile(
                    portalId, organizationId, uniqueFileName,
                    file.getInputStream(), file.getSize(), file.getContentType()
                );
            }
        } catch (Exception e) {
            log.error("Error uploading file to storage", e);
            throw new BusinessException("Failed to upload file to storage", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        // Create file metadata
        FileMetadata fileMetadata = FileMetadata.builder()
                .portalId(portalId)
                .organizationId(organizationId)
                .fileName(uniqueFileName)
                .originalFileName(originalFileName)
                .filePath(storagePath)
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .fileExtension(fileExtension)
                .storageType(FileMetadata.StorageType.valueOf(storageService.getStorageType().toUpperCase()))
                .uploadStatus(FileMetadata.UploadStatus.COMPLETED)
                .uploadedBy(userId)
                .entityType(request != null ? request.getEntityType() : null)
                .entityId(request != null ? request.getEntityId() : null)
                .description(request != null ? request.getDescription() : null)
                .tags(request != null ? request.getTags() : null)
                .isPublic(request != null && request.getIsPublic() != null ? request.getIsPublic() : false)
                .downloadCount(0)
                .createdAt(LocalDateTime.now())
                .build();
        
        if (s3Bucket != null) {
            fileMetadata.setS3Bucket(s3Bucket);
        }
        if (s3Key != null) {
            fileMetadata.setS3Key(s3Key);
        }

        fileMetadata = fileMetadataRepository.save(fileMetadata);
        
        // Publish event
        fileEventPublisher.publishFileUploadedEvent(fileMetadata);
        
        log.info("File uploaded successfully: fileId={}, fileName={}", fileMetadata.getId(), originalFileName);
        
        return mapToFileResponse(fileMetadata);
    }

    public FileResponse getFile(Long fileId, Long organizationId) {
        FileMetadata fileMetadata = fileMetadataRepository
                .findByIdAndOrganizationId(fileId, organizationId)
                .orElseThrow(() -> new BusinessException("File not found", HttpStatus.NOT_FOUND));
        
        return mapToFileResponse(fileMetadata);
    }

    @Transactional
    public InputStream downloadFile(Long fileId, Long organizationId, Long userId) {
        FileMetadata fileMetadata = fileMetadataRepository
                .findByIdAndOrganizationId(fileId, organizationId)
                .orElseThrow(() -> new BusinessException("File not found", HttpStatus.NOT_FOUND));

        // Get storage service based on file's storage type
        FileStorageService storageService;
        if (fileMetadata.getStorageType() == FileMetadata.StorageType.S3) {
            storageService = storageServiceFactory.getS3FileService();
        } else {
            storageService = storageServiceFactory.getLocalFileService();
        }

        // Download from storage
        InputStream inputStream = storageService.downloadFile(fileMetadata.getFilePath());
        
        // Update download count
        fileMetadata.setDownloadCount(fileMetadata.getDownloadCount() + 1);
        fileMetadataRepository.save(fileMetadata);
        
        // Publish event
        fileEventPublisher.publishFileDownloadedEvent(fileMetadata, userId);
        
        log.info("File downloaded: fileId={}, userId={}", fileId, userId);
        
        return inputStream;
    }

    @Transactional
    public void deleteFile(Long fileId, Long organizationId, Long userId) {
        FileMetadata fileMetadata = fileMetadataRepository
                .findByIdAndOrganizationId(fileId, organizationId)
                .orElseThrow(() -> new BusinessException("File not found", HttpStatus.NOT_FOUND));

        // Get storage service based on file's storage type
        FileStorageService storageService;
        if (fileMetadata.getStorageType() == FileMetadata.StorageType.S3) {
            storageService = storageServiceFactory.getS3FileService();
        } else {
            storageService = storageServiceFactory.getLocalFileService();
        }

        // Delete from storage
        try {
            storageService.deleteFile(fileMetadata.getFilePath());
        } catch (Exception e) {
            log.error("Error deleting file from storage: fileId={}", fileId, e);
            // Continue with soft delete even if storage deletion fails
        }

        // Soft delete metadata
        fileMetadataRepository.delete(fileMetadata);
        
        // Publish event
        fileEventPublisher.publishFileDeletedEvent(fileMetadata, userId);
        
        log.info("File deleted: fileId={}, userId={}", fileId, userId);
    }

    public List<FileResponse> getFilesByOrganization(Long organizationId) {
        List<FileMetadata> files = fileMetadataRepository.findByOrganizationId(organizationId);
        return files.stream()
                .map(this::mapToFileResponse)
                .collect(Collectors.toList());
    }

    public List<FileResponse> getFilesByEntity(String entityType, Long entityId) {
        List<FileMetadata> files = fileMetadataRepository.findByEntityTypeAndEntityId(entityType, entityId);
        return files.stream()
                .map(this::mapToFileResponse)
                .collect(Collectors.toList());
    }

    public String getPresignedUrl(Long fileId, Long organizationId, int expirationMinutes) {
        FileMetadata fileMetadata = fileMetadataRepository
                .findByIdAndOrganizationId(fileId, organizationId)
                .orElseThrow(() -> new BusinessException("File not found", HttpStatus.NOT_FOUND));

        if (fileMetadata.getStorageType() != FileMetadata.StorageType.S3) {
            throw new BusinessException("Presigned URLs are only available for S3 storage", HttpStatus.BAD_REQUEST);
        }

        FileStorageService storageService = storageServiceFactory.getS3FileService();
        return storageService.generatePresignedUrl(fileMetadata.getFilePath(), expirationMinutes);
    }

    private FileResponse mapToFileResponse(FileMetadata fileMetadata) {
        return FileResponse.builder()
                .id(fileMetadata.getId())
                .fileName(fileMetadata.getFileName())
                .originalFileName(fileMetadata.getOriginalFileName())
                .fileSize(fileMetadata.getFileSize())
                .contentType(fileMetadata.getContentType())
                .fileExtension(fileMetadata.getFileExtension())
                .entityType(fileMetadata.getEntityType())
                .entityId(fileMetadata.getEntityId())
                .tags(fileMetadata.getTags())
                .description(fileMetadata.getDescription())
                .isPublic(fileMetadata.getIsPublic())
                .downloadCount(fileMetadata.getDownloadCount())
                .uploadStatus(fileMetadata.getUploadStatus() != null ? fileMetadata.getUploadStatus().name() : null)
                .createdAt(fileMetadata.getCreatedAt())
                .build();
    }

    private String extractExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
    }

    private String generateUniqueFileName(String extension) {
        return UUID.randomUUID().toString() + (extension.isEmpty() ? "" : "." + extension);
    }
}

