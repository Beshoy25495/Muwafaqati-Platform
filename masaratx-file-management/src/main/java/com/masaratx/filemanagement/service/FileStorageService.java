package com.masaratx.filemanagement.service;

import java.io.InputStream;

/**
 * Interface for file storage operations.
 * Supports both S3 and local filesystem storage.
 */
public interface FileStorageService {
    
    /**
     * Upload a file to storage.
     * 
     * @param portalId Portal ID
     * @param organizationId Organization ID
     * @param fileName Original file name
     * @param inputStream File input stream
     * @param contentLength File size in bytes
     * @param contentType MIME type
     * @return Storage path/key for the uploaded file
     */
    String uploadFile(Long portalId, Long organizationId, String fileName, 
                     InputStream inputStream, long contentLength, String contentType);
    
    /**
     * Download a file from storage.
     * 
     * @param storagePath Storage path/key of the file
     * @return InputStream of the file content
     */
    InputStream downloadFile(String storagePath);
    
    /**
     * Delete a file from storage.
     * 
     * @param storagePath Storage path/key of the file
     */
    void deleteFile(String storagePath);
    
    /**
     * Check if a file exists in storage.
     * 
     * @param storagePath Storage path/key of the file
     * @return true if file exists, false otherwise
     */
    boolean fileExists(String storagePath);
    
    /**
     * Generate a presigned URL for file access (S3 only).
     * For local storage, returns null or throws UnsupportedOperationException.
     * 
     * @param storagePath Storage path/key of the file
     * @param expirationMinutes URL expiration time in minutes
     * @return Presigned URL or null if not supported
     */
    String generatePresignedUrl(String storagePath, int expirationMinutes);
    
    /**
     * Get the storage type identifier.
     * 
     * @return Storage type (S3 or LOCAL)
     */
    String getStorageType();
}

