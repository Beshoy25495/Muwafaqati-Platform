package com.masaratx.filemanagement.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.filemanagement.dto.FileResponse;
import com.masaratx.filemanagement.dto.FileUploadRequest;
import com.masaratx.filemanagement.service.FileService;
import com.masaratx.filemanagement.service.TenantSecurityService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final TenantSecurityService tenantSecurityService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BaseResponse<FileResponse>> uploadFile(
            @RequestPart("file") MultipartFile file,
            @RequestPart(value = "request", required = false) @Valid FileUploadRequest request) {
        
        // Get tenant and user from security context (validated by interceptor)
        Long portalId = tenantSecurityService.getPortalId();
        Long organizationId = tenantSecurityService.getOrganizationId();
        Long userId = tenantSecurityService.getUserId();

        if (request == null) {
            request = new FileUploadRequest();
        }

        log.info("File upload request: fileName={}, organizationId={}", file.getOriginalFilename(), organizationId);
        FileResponse response = fileService.uploadFile(file, request, portalId, organizationId, userId);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("File uploaded successfully", response));
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<BaseResponse<FileResponse>> getFile(@PathVariable Long fileId) {
        Long organizationId = tenantSecurityService.getOrganizationId();
        FileResponse response = fileService.getFile(fileId, organizationId);
        return ResponseEntity.ok(BaseResponse.success("File retrieved successfully", response));
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<InputStreamResource> downloadFile(
            @PathVariable Long fileId,
            HttpServletResponse httpResponse) {
        
        Long organizationId = tenantSecurityService.getOrganizationId();
        Long userId = tenantSecurityService.getUserId();
        InputStream inputStream = fileService.downloadFile(fileId, organizationId, userId);
        FileResponse fileInfo = fileService.getFile(fileId, organizationId);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(fileInfo.getContentType()));
        headers.setContentDispositionFormData("attachment", fileInfo.getOriginalFileName());
        headers.setContentLength(fileInfo.getFileSize());

        return ResponseEntity.ok()
                .headers(headers)
                .body(new InputStreamResource(inputStream));
    }

    @DeleteMapping("/{fileId}")
    public ResponseEntity<BaseResponse<Void>> deleteFile(@PathVariable Long fileId) {
        Long organizationId = tenantSecurityService.getOrganizationId();
        Long userId = tenantSecurityService.getUserId();
        fileService.deleteFile(fileId, organizationId, userId);
        return ResponseEntity.ok(BaseResponse.success("File deleted successfully", null));
    }

    @GetMapping
    public ResponseEntity<BaseResponse<List<FileResponse>>> getFiles(
            @RequestParam(value = "entityType", required = false) String entityType,
            @RequestParam(value = "entityId", required = false) Long entityId) {
        
        Long organizationId = tenantSecurityService.getOrganizationId();

        List<FileResponse> files;
        if (entityType != null && entityId != null) {
            files = fileService.getFilesByEntity(entityType, entityId);
        } else {
            files = fileService.getFilesByOrganization(organizationId);
        }

        return ResponseEntity.ok(BaseResponse.success("Files retrieved successfully", files));
    }

    @GetMapping("/{fileId}/presigned-url")
    public ResponseEntity<BaseResponse<String>> getPresignedUrl(
            @PathVariable Long fileId,
            @RequestParam(value = "expirationMinutes", defaultValue = "60") int expirationMinutes) {
        
        Long organizationId = tenantSecurityService.getOrganizationId();
        String presignedUrl = fileService.getPresignedUrl(fileId, organizationId, expirationMinutes);
        return ResponseEntity.ok(BaseResponse.success("Presigned URL generated successfully", presignedUrl));
    }
}

