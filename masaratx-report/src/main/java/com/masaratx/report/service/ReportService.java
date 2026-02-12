package com.masaratx.report.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.report.dto.ReportExecutionRequest;
import com.masaratx.report.dto.ReportExecutionResponse;
import com.masaratx.report.entity.ReportDefinition;
import com.masaratx.report.entity.ReportExecution;
import com.masaratx.report.mapper.ReportMapper;
import com.masaratx.report.repository.ReportDefinitionRepository;
import com.masaratx.report.repository.ReportExecutionRepository;
import com.masaratx.report.service.export.ReportExportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Main service for generating and executing reports.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReportDefinitionRepository reportDefinitionRepository;
    private final ReportExecutionRepository reportExecutionRepository;
    private final ReportDataService reportDataService;
    private final List<ReportExportService> exportServices;
    private final ReportMapper reportMapper;
    private final com.masaratx.report.config.ReportConfig reportConfig;

    @Transactional
    public ReportExecutionResponse generateReport(ReportExecutionRequest request, Long executedBy) {
        log.info("Generating report: {}", request.getReportDefinitionId());

        long startTime = System.currentTimeMillis();

        // Get report definition
        ReportDefinition reportDefinition = reportDefinitionRepository.findById(request.getReportDefinitionId())
                .orElseThrow(() -> new BusinessException("Report definition not found", HttpStatus.NOT_FOUND));

        if (!reportDefinition.getIsActive()) {
            throw new BusinessException("Report definition is not active", HttpStatus.BAD_REQUEST);
        }

        // Determine export format
        ReportDefinition.ExportFormat exportFormat = request.getExportFormat() != null
                ? request.getExportFormat()
                : reportDefinition.getDefaultFormat();

        // Create execution record
        ReportExecution execution = reportMapper.toEntity(request);
        execution.setReportDefinition(reportDefinition);
        execution.setOrganizationId(request.getOrganizationId());
        execution.setExportFormat(exportFormat);
        execution.setExecutedBy(executedBy);
        execution.setStatus(ReportExecution.ExecutionStatus.IN_PROGRESS);
        execution = reportExecutionRepository.save(execution);

        try {
            // Fetch data
            List<Map<String, Object>> data = reportDataService.fetchReportData(
                    reportDefinition, request.getParameters());

            // Export to file
            ReportExportService exportService = getExportService(exportFormat);
            Resource resource = exportService.export(reportDefinition, data, request.getParameters());

            // Save file
            String filePath = saveReportFile(execution.getId(), exportService.getFileExtension(), resource);

            // Update execution
            execution.setStatus(ReportExecution.ExecutionStatus.COMPLETED);
            execution.setFilePath(filePath);
            execution.setFileSize(resource.contentLength());
            execution.setRowCount(data.size());
            execution.setCompletedAt(LocalDateTime.now());
            execution.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            execution = reportExecutionRepository.save(execution);

            log.info("Report generated successfully: {}", execution.getId());
            return reportMapper.toResponse(execution);

        } catch (Exception e) {
            log.error("Error generating report", e);
            execution.setStatus(ReportExecution.ExecutionStatus.FAILED);
            execution.setErrorMessage(e.getMessage());
            execution.setCompletedAt(LocalDateTime.now());
            execution.setExecutionTimeMs(System.currentTimeMillis() - startTime);
            reportExecutionRepository.save(execution);
            throw new BusinessException("Failed to generate report: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private ReportExportService getExportService(ReportDefinition.ExportFormat format) {
        return exportServices.stream()
                .filter(service -> service.supports(format))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Export format not supported: " + format, HttpStatus.BAD_REQUEST));
    }

    private String saveReportFile(Long executionId, String extension, Resource resource) throws IOException {
        // Create reports directory if it doesn't exist
        Path reportsDir = Paths.get(reportConfig.getStoragePath());
        if (!Files.exists(reportsDir)) {
            Files.createDirectories(reportsDir);
        }

        // Save file
        String fileName = "report_" + executionId + "_" + System.currentTimeMillis() + "." + extension;
        Path filePath = reportsDir.resolve(fileName);
        Files.copy(resource.getInputStream(), filePath);

        return filePath.toString();
    }

    @Transactional(readOnly = true)
    public ReportExecutionResponse getExecutionById(Long id) {
        ReportExecution execution = reportExecutionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Report execution not found", HttpStatus.NOT_FOUND));

        return reportMapper.toResponse(execution);
    }

    @Transactional(readOnly = true)
    public List<ReportExecutionResponse> getExecutionsByOrganization(Long organizationId) {
        List<ReportExecution> executions = reportExecutionRepository
                .findByOrganizationIdOrderByExecutedAtDesc(organizationId);
        return reportMapper.toExecutionResponseList(executions);
    }

    @Transactional(readOnly = true)
    public Resource downloadReport(Long executionId) {
        ReportExecution execution = reportExecutionRepository.findById(executionId)
                .orElseThrow(() -> new BusinessException("Report execution not found", HttpStatus.NOT_FOUND));

        if (execution.getStatus() != ReportExecution.ExecutionStatus.COMPLETED) {
            throw new BusinessException("Report is not ready for download", HttpStatus.BAD_REQUEST);
        }

        if (execution.getFilePath() == null) {
            throw new BusinessException("Report file not found", HttpStatus.NOT_FOUND);
        }

        try {
            Path filePath = Paths.get(execution.getFilePath());
            if (!Files.exists(filePath)) {
                throw new BusinessException("Report file does not exist", HttpStatus.NOT_FOUND);
            }
            return new org.springframework.core.io.FileSystemResource(filePath.toFile());
        } catch (Exception e) {
            log.error("Error reading report file", e);
            throw new BusinessException("Failed to read report file", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

