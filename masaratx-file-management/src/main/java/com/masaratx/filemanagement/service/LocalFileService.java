package com.masaratx.filemanagement.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LocalFileService implements FileStorageService {

    @Value("${masaratx.file.local-storage-path:/tmp/masaratx-files}")
    private String localStoragePath;

    @Override
    public String uploadFile(Long portalId, Long organizationId, String fileName, 
                            InputStream inputStream, long contentLength, String contentType) {
        try {
            // Generate storage path
            String storagePath = generateLocalPath(portalId, organizationId, fileName);
            Path filePath = Paths.get(localStoragePath, storagePath);
            
            // Create parent directories if they don't exist
            Files.createDirectories(filePath.getParent());
            
            // Copy file to local storage
            Files.copy(inputStream, filePath, StandardCopyOption.REPLACE_EXISTING);
            
            log.info("File uploaded to local storage: path={}", filePath);
            return storagePath;
        } catch (Exception e) {
            log.error("Error uploading file to local storage", e);
            throw new RuntimeException("Failed to upload file to local storage", e);
        }
    }

    @Override
    public InputStream downloadFile(String storagePath) {
        try {
            Path filePath = Paths.get(localStoragePath, storagePath);
            if (!Files.exists(filePath)) {
                throw new FileNotFoundException("File not found: " + filePath);
            }
            return new FileInputStream(filePath.toFile());
        } catch (Exception e) {
            log.error("Error downloading file from local storage: path={}", storagePath, e);
            throw new RuntimeException("Failed to download file from local storage", e);
        }
    }

    @Override
    public void deleteFile(String storagePath) {
        try {
            Path filePath = Paths.get(localStoragePath, storagePath);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("File deleted from local storage: path={}", filePath);
            } else {
                log.warn("File not found for deletion: path={}", filePath);
            }
        } catch (Exception e) {
            log.error("Error deleting file from local storage: path={}", storagePath, e);
            throw new RuntimeException("Failed to delete file from local storage", e);
        }
    }

    @Override
    public boolean fileExists(String storagePath) {
        try {
            Path filePath = Paths.get(localStoragePath, storagePath);
            return Files.exists(filePath);
        } catch (Exception e) {
            log.error("Error checking file existence in local storage: path={}", storagePath, e);
            return false;
        }
    }

    @Override
    public String generatePresignedUrl(String storagePath, int expirationMinutes) {
        // Presigned URLs are not supported for local storage
        log.warn("Presigned URLs are not supported for local storage");
        return null;
    }

    @Override
    public String getStorageType() {
        return "LOCAL";
    }

    /**
     * Get the full file path for a given storage path.
     * Used for migration purposes.
     */
    public Path getFullFilePath(String storagePath) {
        return Paths.get(localStoragePath, storagePath);
    }

    /**
     * Generate local storage path structure.
     */
    private String generateLocalPath(Long portalId, Long organizationId, String fileName) {
        String uniqueId = UUID.randomUUID().toString();
        String timestamp = String.valueOf(System.currentTimeMillis());
        return String.format("portals/%d/organizations/%d/%s/%s", 
                portalId, organizationId, timestamp, uniqueId + "_" + fileName);
    }
}

