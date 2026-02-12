package com.masaratx.filemanagement.schedule;

import com.masaratx.filemanagement.entity.FileMetadata;
import com.masaratx.filemanagement.repository.FileMetadataRepository;
import com.masaratx.filemanagement.service.LocalFileService;
import com.masaratx.filemanagement.service.S3FileService;
import com.masaratx.filemanagement.service.StorageServiceFactory;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service to migrate files from local storage to S3.
 * Runs at end of day (11:59 PM) to migrate files that were stored locally.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FileMigrationService {

    private final FileMetadataRepository fileMetadataRepository;
    private final StorageServiceFactory storageServiceFactory;
    private final LocalFileService localFileService;
    private final S3FileService s3FileService;

    /**
     * Scheduled task to migrate files from local storage to S3 at end of day.
     * Runs daily at 23:59:59.
     */
    @Scheduled(cron = "59 59 23 * * ?") // Run at 11:59:59 PM every day
    public void migrateFilesToS3() {
        log.info("Starting scheduled file migration from local to S3 at {}", LocalDateTime.now());
        
        // Only migrate if S3 is enabled
        if (!storageServiceFactory.isS3Enabled()) {
            log.info("S3 is not enabled, skipping migration");
            return;
        }

        try {
            // Find all files stored locally that haven't been deleted
            List<FileMetadata> localFiles = fileMetadataRepository.findByStorageTypeAndUploadStatusNot(
                    FileMetadata.StorageType.LOCAL,
                    FileMetadata.UploadStatus.DELETED
            );

            if (localFiles.isEmpty()) {
                log.info("No files to migrate");
                return;
            }

            log.info("Found {} files to migrate", localFiles.size());
            int successCount = 0;
            int failureCount = 0;

            for (FileMetadata fileMetadata : localFiles) {
                try {
                    migrateFileToS3(fileMetadata);
                    successCount++;
                } catch (Exception e) {
                    log.error("Failed to migrate file id={}, path={}", 
                            fileMetadata.getId(), fileMetadata.getFilePath(), e);
                    failureCount++;
                }
            }

            log.info("Migration completed: {} succeeded, {} failed out of {} total files", 
                    successCount, failureCount, localFiles.size());
        } catch (Exception e) {
            log.error("Error during file migration", e);
        }
    }

    /**
     * Migrate a single file from local storage to S3.
     */
    @Transactional
    public void migrateFileToS3(FileMetadata fileMetadata) {
        if (fileMetadata.getStorageType() != FileMetadata.StorageType.LOCAL) {
            log.warn("File id={} is not stored locally, skipping migration", fileMetadata.getId());
            return;
        }

        if (!storageServiceFactory.isS3Enabled()) {
            log.warn("S3 is not enabled, cannot migrate file id={}", fileMetadata.getId());
            return;
        }

        log.info("Migrating file id={}, path={} to S3", fileMetadata.getId(), fileMetadata.getFilePath());

        try {
            // Get local file path
            Path localFilePath = localFileService.getFullFilePath(fileMetadata.getFilePath());
            
            if (!Files.exists(localFilePath)) {
                log.warn("Local file not found: {}, marking as failed", localFilePath);
                fileMetadata.setUploadStatus(FileMetadata.UploadStatus.FAILED);
                fileMetadataRepository.save(fileMetadata);
                return;
            }

            // Read file from local storage
            try (InputStream fileInputStream = Files.newInputStream(localFilePath)) {
                // Upload to S3
                String s3Key = s3FileService.uploadFile(
                        fileMetadata.getPortalId(),
                        fileMetadata.getOrganizationId(),
                        fileMetadata.getOriginalFileName(),
                        fileInputStream,
                        fileMetadata.getFileSize(),
                        fileMetadata.getContentType()
                );

                // Save original local path before updating
                String originalLocalPath = fileMetadata.getFilePath();

                // Update metadata
                fileMetadata.setStorageType(FileMetadata.StorageType.S3);
                fileMetadata.setFilePath(s3Key);
                fileMetadata.setS3Bucket(s3FileService.getBucketName());
                fileMetadata.setS3Key(s3Key);
                fileMetadata.setUploadStatus(FileMetadata.UploadStatus.COMPLETED);
                fileMetadataRepository.save(fileMetadata);

                // Delete local file after successful migration (use original path)
                try {
                    localFileService.deleteFile(originalLocalPath);
                    log.info("Successfully migrated and deleted local file: id={}, s3Key={}", 
                            fileMetadata.getId(), s3Key);
                } catch (Exception e) {
                    log.warn("File migrated to S3 but failed to delete local file: id={}, path={}", 
                            fileMetadata.getId(), originalLocalPath, e);
                    // Migration is still considered successful
                }
            }
        } catch (Exception e) {
            log.error("Error migrating file id={} to S3", fileMetadata.getId(), e);
            fileMetadata.setUploadStatus(FileMetadata.UploadStatus.FAILED);
            fileMetadataRepository.save(fileMetadata);
            throw new RuntimeException("Failed to migrate file to S3", e);
        }
    }

    /**
     * Manually trigger migration for a specific file.
     */
    @Transactional
    public void migrateFileById(Long fileId) {
        FileMetadata fileMetadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found: " + fileId));
        migrateFileToS3(fileMetadata);
    }
}

