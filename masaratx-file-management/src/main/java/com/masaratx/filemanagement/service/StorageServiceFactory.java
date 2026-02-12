package com.masaratx.filemanagement.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Factory to select the appropriate storage service based on configuration.
 * Falls back to local storage if S3 is disabled.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class StorageServiceFactory {

    /**
     * -- GETTER --
     *  Get S3 file service (for migration purposes).
     */
    @Getter
    private final S3FileService s3FileService;
    /**
     * -- GETTER --
     *  Get local file service (for migration purposes).
     */
    @Getter
    private final LocalFileService localFileService;

    @Value("${masaratx.file.storage-type:local}")
    private String storageType;

    /**
     * Get the active storage service based on configuration.
     * If storage-type is "s3" and S3 is enabled, returns S3FileService.
     * Otherwise, returns LocalFileService.
     */
    public FileStorageService getStorageService() {
        return getStorageService(false);
    }

    /**
     * Get storage service, optionally forcing local storage.
     * 
     * @param forceLocal If true, always return local storage service
     * @return The appropriate storage service
     */
    public FileStorageService getStorageService(boolean forceLocal) {
        if (forceLocal || !isS3Enabled()) {
            log.debug("Using local storage service");
            return localFileService;
        }
        
        log.debug("Using S3 storage service");
        return s3FileService;
    }

    /**
     * Check if S3 is enabled and configured.
     */
    public boolean isS3Enabled() {
        return "s3".equalsIgnoreCase(storageType);
    }

}

