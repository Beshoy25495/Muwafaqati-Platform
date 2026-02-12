package com.masaratx.report.controller;

import com.masaratx.common.dto.BaseResponse;
import com.masaratx.report.dto.ReportDefinitionRequest;
import com.masaratx.report.dto.ReportDefinitionResponse;
import com.masaratx.report.entity.ReportDefinition;
import com.masaratx.report.service.ReportDefinitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/report-definitions")
@RequiredArgsConstructor
public class ReportDefinitionController {

    private final ReportDefinitionService reportDefinitionService;

    @PostMapping
    public ResponseEntity<BaseResponse<ReportDefinitionResponse>> createReportDefinition(
            @Valid @RequestBody ReportDefinitionRequest request,
            @RequestHeader("X-Organization-Id") Long organizationId) {
        ReportDefinitionResponse response = reportDefinitionService.createReportDefinition(request, organizationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(BaseResponse.success("Report definition created successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponse<ReportDefinitionResponse>> getReportDefinition(@PathVariable Long id) {
        ReportDefinitionResponse response = reportDefinitionService.getReportDefinitionById(id);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<BaseResponse<ReportDefinitionResponse>> getReportDefinitionByCode(
            @PathVariable String code) {
        ReportDefinitionResponse response = reportDefinitionService.getReportDefinitionByCode(code);
        return ResponseEntity.ok(BaseResponse.success(response));
    }

    @GetMapping("/organization/{organizationId}")
    public ResponseEntity<BaseResponse<List<ReportDefinitionResponse>>> getReportDefinitionsByOrganization(
            @PathVariable Long organizationId) {
        List<ReportDefinitionResponse> reports = reportDefinitionService.getReportDefinitionsByOrganization(organizationId);
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @GetMapping("/organization/{organizationId}/category/{category}")
    public ResponseEntity<BaseResponse<List<ReportDefinitionResponse>>> getReportDefinitionsByCategory(
            @PathVariable Long organizationId,
            @PathVariable ReportDefinition.ReportCategory category) {
        List<ReportDefinitionResponse> reports = reportDefinitionService.getReportDefinitionsByCategory(organizationId, category);
        return ResponseEntity.ok(BaseResponse.success(reports));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponse<ReportDefinitionResponse>> updateReportDefinition(
            @PathVariable Long id,
            @Valid @RequestBody ReportDefinitionRequest request) {
        ReportDefinitionResponse response = reportDefinitionService.updateReportDefinition(id, request);
        return ResponseEntity.ok(BaseResponse.success("Report definition updated successfully", response));
    }

    @PutMapping("/{id}/activate")
    public ResponseEntity<BaseResponse<ReportDefinitionResponse>> activateReportDefinition(@PathVariable Long id) {
        reportDefinitionService.activateReportDefinition(id);
        ReportDefinitionResponse response = reportDefinitionService.getReportDefinitionById(id);
        return ResponseEntity.ok(BaseResponse.success("Report definition activated", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponse<Void>> deleteReportDefinition(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) Long deletedBy) {
        Long userId = deletedBy != null ? deletedBy : 0L; // TODO: Get from security context
        reportDefinitionService.deleteReportDefinition(id, userId);
        return ResponseEntity.ok(BaseResponse.success("Report definition deleted successfully", null));
    }
}

