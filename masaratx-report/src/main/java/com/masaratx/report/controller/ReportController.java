package com.masaratx.report.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.report.dto.ReportExecutionRequest;
import com.masaratx.report.dto.ReportExecutionResponse;
import com.masaratx.report.service.ReportService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping("/generate")
    public ResponseEntity<BaseResponse<ReportExecutionResponse>> generateReport(
            @Valid @RequestBody ReportExecutionRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long executedBy) {
        Long userId = executedBy != null ? executedBy : 0L; // TODO: Get from security context
        ReportExecutionResponse response = reportService.generateReport(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Report generation started", response));
    }

    @GetMapping("/executions/{id}")
    public ResponseEntity<BaseResponse<ReportExecutionResponse>> getExecution(@PathVariable Long id) {
        ReportExecutionResponse response = reportService.getExecutionById(id);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/executions/organization/{organizationId}")
    public ResponseEntity<BaseResponse<List<ReportExecutionResponse>>> getExecutionsByOrganization(
            @PathVariable Long organizationId) {
        List<ReportExecutionResponse> executions = reportService.getExecutionsByOrganization(organizationId);
        return ResponseEntity.ok(BaseResponse.success(executions));
    }

    @GetMapping("/executions/{id}/download")
    public ResponseEntity<Resource> downloadReport(@PathVariable Long id) {
        Resource resource = reportService.downloadReport(id);
        
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }
}

