package com.masaratx.report.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.report.dto.ReportDefinitionRequest;
import com.masaratx.report.dto.ReportDefinitionResponse;
import com.masaratx.report.entity.ReportDefinition;
import com.masaratx.report.mapper.ReportMapper;
import com.masaratx.report.repository.ReportDefinitionRepository;
import com.masaratx.report.repository.ReportExecutionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for managing report definitions.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportDefinitionService {

    private final ReportDefinitionRepository reportDefinitionRepository;
    private final ReportExecutionRepository reportExecutionRepository;
    private final ReportMapper reportMapper;

    @Transactional
    public ReportDefinitionResponse createReportDefinition(ReportDefinitionRequest request, Long organizationId) {
        log.info("Creating report definition: {}", request.getCode());

        if (reportDefinitionRepository.existsByCode(request.getCode())) {
            throw new BusinessException("Report with code already exists", HttpStatus.CONFLICT);
        }

        ReportDefinition definition = reportMapper.toEntity(request);
        definition.setOrganizationId(organizationId);
        definition.setIsActive(true);

        ReportDefinition saved = reportDefinitionRepository.save(definition);
        log.info("Report definition created: {}", saved.getId());

        return reportMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ReportDefinitionResponse getReportDefinitionById(Long id) {
        ReportDefinition definition = reportDefinitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Report definition not found", HttpStatus.NOT_FOUND));

        ReportDefinitionResponse response = reportMapper.toResponse(definition);
        response.setTotalExecutions(reportExecutionRepository.countSuccessfulExecutions(definition));
        return response;
    }

    @Transactional(readOnly = true)
    public ReportDefinitionResponse getReportDefinitionByCode(String code) {
        ReportDefinition definition = reportDefinitionRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("Report definition not found", HttpStatus.NOT_FOUND));

        ReportDefinitionResponse response = reportMapper.toResponse(definition);
        response.setTotalExecutions(reportExecutionRepository.countSuccessfulExecutions(definition));
        return response;
    }

    @Transactional(readOnly = true)
    public List<ReportDefinitionResponse> getReportDefinitionsByOrganization(Long organizationId) {
        List<ReportDefinition> definitions = reportDefinitionRepository
                .findByOrganizationIdAndIsActive(organizationId, true);
        return reportMapper.toResponseList(definitions);
    }

    @Transactional(readOnly = true)
    public List<ReportDefinitionResponse> getReportDefinitionsByCategory(Long organizationId, 
                                                                         ReportDefinition.ReportCategory category) {
        List<ReportDefinition> definitions = reportDefinitionRepository
                .findByOrganizationIdAndCategory(organizationId, category);
        return reportMapper.toResponseList(definitions);
    }

    @Transactional
    public ReportDefinitionResponse updateReportDefinition(Long id, ReportDefinitionRequest request) {
        log.info("Updating report definition: {}", id);

        ReportDefinition definition = reportDefinitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Report definition not found", HttpStatus.NOT_FOUND));

        // Update fields
        definition.setName(request.getName());
        definition.setDescription(request.getDescription());
        definition.setCategory(request.getCategory());
        definition.setDataSourceType(request.getDataSourceType());
        definition.setQuerySql(request.getQuerySql());
        definition.setApiEndpoint(request.getApiEndpoint());
        definition.setParametersJson(request.getParametersJson());
        definition.setColumnsJson(request.getColumnsJson());
        definition.setFormattingJson(request.getFormattingJson());
        definition.setIsScheduled(request.getIsScheduled());
        definition.setScheduleCron(request.getScheduleCron());
        if (request.getDefaultFormat() != null) {
            definition.setDefaultFormat(request.getDefaultFormat());
        }

        ReportDefinition saved = reportDefinitionRepository.save(definition);
        return reportMapper.toResponse(saved);
    }

    @Transactional
    public void deleteReportDefinition(Long id, Long deletedBy) {
        log.info("Soft deleting report definition: {}", id);

        ReportDefinition definition = reportDefinitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Report definition not found", HttpStatus.NOT_FOUND));

        definition.softDelete(deletedBy);
        definition.setIsActive(false);
        reportDefinitionRepository.save(definition);
    }

    @Transactional
    public void activateReportDefinition(Long id) {
        ReportDefinition definition = reportDefinitionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Report definition not found", HttpStatus.NOT_FOUND));

        definition.setIsActive(true);
        reportDefinitionRepository.save(definition);
    }
}

