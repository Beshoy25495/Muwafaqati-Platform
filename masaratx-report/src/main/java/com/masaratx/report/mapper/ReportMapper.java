package com.masaratx.report.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.report.dto.ReportDefinitionRequest;
import com.masaratx.report.dto.ReportDefinitionResponse;
import com.masaratx.report.dto.ReportExecutionRequest;
import com.masaratx.report.dto.ReportExecutionResponse;
import com.masaratx.report.entity.ReportDefinition;
import com.masaratx.report.entity.ReportExecution;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;
import java.util.Map;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        uses = {ObjectMapper.class})
public interface ReportMapper {

    // ReportDefinition mappings
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "organizationId", ignore = true)
    @Mapping(target = "executions", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "deleted", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    @Mapping(target = "deletedBy", ignore = true)
    ReportDefinition toEntity(ReportDefinitionRequest request);

    @Mapping(target = "totalExecutions", ignore = true)
    ReportDefinitionResponse toResponse(ReportDefinition definition);

    List<ReportDefinitionResponse> toResponseList(List<ReportDefinition> definitions);

    // ReportExecution mappings
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reportDefinition", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "filePath", ignore = true)
    @Mapping(target = "fileSize", ignore = true)
    @Mapping(target = "rowCount", ignore = true)
    @Mapping(target = "executedBy", ignore = true)
    @Mapping(target = "executedAt", ignore = true)
    @Mapping(target = "completedAt", ignore = true)
    @Mapping(target = "errorMessage", ignore = true)
    @Mapping(target = "executionTimeMs", ignore = true)
    @Mapping(target = "parametersJson", expression = "java(convertParametersToJson(request.getParameters()))")
    ReportExecution toEntity(ReportExecutionRequest request);

    @Mapping(target = "reportCode", source = "reportDefinition.code")
    @Mapping(target = "reportName", source = "reportDefinition.name")
    @Mapping(target = "downloadUrl", expression = "java(generateDownloadUrl(execution))")
    ReportExecutionResponse toResponse(ReportExecution execution);

    List<ReportExecutionResponse> toExecutionResponseList(List<ReportExecution> executions);

    default String convertParametersToJson(Map<String, Object> parameters) {
        if (parameters == null || parameters.isEmpty()) {
            return null;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(parameters);
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    default String generateDownloadUrl(ReportExecution execution) {
        if (execution.getFilePath() == null) {
            return null;
        }
        return "/api/reports/executions/" + execution.getId() + "/download";
    }
}

