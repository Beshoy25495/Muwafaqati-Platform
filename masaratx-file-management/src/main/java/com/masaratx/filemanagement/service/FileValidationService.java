package com.masaratx.filemanagement.service;

import com.masaratx.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
public class FileValidationService {

    @Value("${masaratx.file.max-file-size:104857600}") // 100MB default
    private long maxFileSize;

    @Value("${masaratx.file.allowed-extensions:pdf,doc,docx,xls,xlsx,ppt,pptx,jpg,jpeg,png,gif,zip,rar,txt,csv}")
    private String allowedExtensions;

    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("File is required", HttpStatus.BAD_REQUEST);
        }

        // Check file size
        if (file.getSize() > maxFileSize) {
            throw new BusinessException(
                    String.format("File size exceeds maximum allowed size of %d bytes", maxFileSize),
                    HttpStatus.BAD_REQUEST
            );
        }

        // Check file extension
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            throw new BusinessException("File name is required", HttpStatus.BAD_REQUEST);
        }

        String extension = extractExtension(fileName);
        if (extension.isEmpty()) {
            throw new BusinessException("File extension is required", HttpStatus.BAD_REQUEST);
        }

        List<String> allowedExtList = Arrays.asList(allowedExtensions.toLowerCase().split(","));
        if (!allowedExtList.contains(extension.toLowerCase())) {
            throw new BusinessException(
                    String.format("File extension '%s' is not allowed. Allowed extensions: %s", extension, allowedExtensions),
                    HttpStatus.BAD_REQUEST
            );
        }

        // Check content type
        String contentType = file.getContentType();
        if (contentType == null || contentType.isEmpty()) {
            log.warn("Content type is missing for file: {}", fileName);
        }

        log.debug("File validation passed: fileName={}, size={}, extension={}", fileName, file.getSize(), extension);
    }

    private String extractExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "";
    }
}

