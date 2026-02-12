package com.masaratx.filemanagement.client;

import com.masaratx.filemanagement.dto.FileResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;

/**
 * REST client for file management service
 * Used by other services to communicate with file management via REST APIs
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FileManagementClient {

    private final RestTemplate restTemplate;

    @Value("${masaratx.file-management.service-url:http://localhost:8086}")
    private String fileManagementServiceUrl;

    public FileResponse uploadFile(MultipartFile file, Long portalId, Long organizationId, Long userId) {
        try {
            String url = fileManagementServiceUrl + "/api/files/upload";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);
            headers.set("X-Portal-Id", String.valueOf(portalId));
            headers.set("X-Organization-Id", String.valueOf(organizationId));
            headers.set("X-User-Id", String.valueOf(userId));

            Resource resource = new org.springframework.core.io.InputStreamResource(file.getInputStream()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            };

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", resource);

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            ResponseEntity<com.masaratx.common.dto.BaseResponse<FileResponse>> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    requestEntity,
                    new org.springframework.core.ParameterizedTypeReference<com.masaratx.common.dto.BaseResponse<FileResponse>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getData();
            }
            
            throw new RuntimeException("Failed to upload file");
        } catch (Exception e) {
            log.error("Error uploading file via REST client", e);
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }

    public FileResponse getFile(Long fileId, Long portalId, Long organizationId) {
        try {
            String url = fileManagementServiceUrl + "/api/files/" + fileId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Portal-Id", String.valueOf(portalId));
            headers.set("X-Organization-Id", String.valueOf(organizationId));

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<com.masaratx.common.dto.BaseResponse<FileResponse>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    requestEntity,
                    new org.springframework.core.ParameterizedTypeReference<com.masaratx.common.dto.BaseResponse<FileResponse>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getData();
            }
            
            throw new RuntimeException("File not found");
        } catch (Exception e) {
            log.error("Error getting file via REST client", e);
            throw new RuntimeException("Failed to get file: " + e.getMessage(), e);
        }
    }

    public InputStream downloadFile(Long fileId, Long portalId, Long organizationId, Long userId) {
        try {
            String url = fileManagementServiceUrl + "/api/files/" + fileId + "/download";
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Portal-Id", String.valueOf(portalId));
            headers.set("X-Organization-Id", String.valueOf(organizationId));
            headers.set("X-User-Id", String.valueOf(userId));

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<org.springframework.core.io.Resource> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    requestEntity,
                    org.springframework.core.io.Resource.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getInputStream();
            }
            
            throw new RuntimeException("Failed to download file");
        } catch (Exception e) {
            log.error("Error downloading file via REST client", e);
            throw new RuntimeException("Failed to download file: " + e.getMessage(), e);
        }
    }

    public void deleteFile(Long fileId, Long portalId, Long organizationId, Long userId) {
        try {
            String url = fileManagementServiceUrl + "/api/files/" + fileId;
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Portal-Id", String.valueOf(portalId));
            headers.set("X-Organization-Id", String.valueOf(organizationId));
            headers.set("X-User-Id", String.valueOf(userId));

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            restTemplate.exchange(url, HttpMethod.DELETE, requestEntity, Void.class);
        } catch (Exception e) {
            log.error("Error deleting file via REST client", e);
            throw new RuntimeException("Failed to delete file: " + e.getMessage(), e);
        }
    }

    public String getPresignedUrl(Long fileId, Long portalId, Long organizationId, int expirationMinutes) {
        try {
            String url = fileManagementServiceUrl + "/api/files/" + fileId + "/presigned-url?expirationMinutes=" + expirationMinutes;
            
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Portal-Id", String.valueOf(portalId));
            headers.set("X-Organization-Id", String.valueOf(organizationId));

            HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

            ResponseEntity<com.masaratx.common.dto.BaseResponse<String>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    requestEntity,
                    new org.springframework.core.ParameterizedTypeReference<com.masaratx.common.dto.BaseResponse<String>>() {}
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return response.getBody().getData();
            }
            
            throw new RuntimeException("Failed to get presigned URL");
        } catch (Exception e) {
            log.error("Error getting presigned URL via REST client", e);
            throw new RuntimeException("Failed to get presigned URL: " + e.getMessage(), e);
        }
    }
}

