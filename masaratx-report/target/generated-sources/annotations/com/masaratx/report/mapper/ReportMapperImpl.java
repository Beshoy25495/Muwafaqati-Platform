package com.masaratx.report.mapper;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.report.dto.ReportDefinitionRequest;
import com.masaratx.report.dto.ReportDefinitionResponse;
import com.masaratx.report.dto.ReportExecutionRequest;
import com.masaratx.report.dto.ReportExecutionResponse;
import com.masaratx.report.entity.ReportDefinition;
import com.masaratx.report.entity.ReportExecution;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-12-31T21:21:56+0200",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.44.0.v20251118-1623, environment: Java 21.0.9 (Eclipse Adoptium)"
)
@Component
public class ReportMapperImpl implements ReportMapper {

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public ReportDefinition toEntity(ReportDefinitionRequest request) {
        if ( request == null ) {
            return null;
        }

        ReportDefinition.ReportDefinitionBuilder<?, ?> reportDefinition = ReportDefinition.builder();

        try {
            reportDefinition.apiEndpoint( objectMapper.writeValueAsString( request.getApiEndpoint() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportDefinition.category( request.getCategory() );
        try {
            reportDefinition.code( objectMapper.writeValueAsString( request.getCode() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinition.columnsJson( objectMapper.writeValueAsString( request.getColumnsJson() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportDefinition.dataSourceType( request.getDataSourceType() );
        reportDefinition.defaultFormat( request.getDefaultFormat() );
        try {
            reportDefinition.description( objectMapper.writeValueAsString( request.getDescription() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinition.formattingJson( objectMapper.writeValueAsString( request.getFormattingJson() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportDefinition.isScheduled( request.getIsScheduled() );
        try {
            reportDefinition.name( objectMapper.writeValueAsString( request.getName() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinition.parametersJson( objectMapper.writeValueAsString( request.getParametersJson() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinition.querySql( objectMapper.writeValueAsString( request.getQuerySql() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinition.scheduleCron( objectMapper.writeValueAsString( request.getScheduleCron() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }

        return reportDefinition.build();
    }

    @Override
    public ReportDefinitionResponse toResponse(ReportDefinition definition) {
        if ( definition == null ) {
            return null;
        }

        ReportDefinitionResponse.ReportDefinitionResponseBuilder reportDefinitionResponse = ReportDefinitionResponse.builder();

        try {
            reportDefinitionResponse.apiEndpoint( objectMapper.writeValueAsString( definition.getApiEndpoint() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportDefinitionResponse.category( definition.getCategory() );
        try {
            reportDefinitionResponse.code( objectMapper.writeValueAsString( definition.getCode() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinitionResponse.columnsJson( objectMapper.writeValueAsString( definition.getColumnsJson() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportDefinitionResponse.dataSourceType( definition.getDataSourceType() );
        reportDefinitionResponse.defaultFormat( definition.getDefaultFormat() );
        try {
            reportDefinitionResponse.description( objectMapper.writeValueAsString( definition.getDescription() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinitionResponse.formattingJson( objectMapper.writeValueAsString( definition.getFormattingJson() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportDefinitionResponse.id( definition.getId() );
        reportDefinitionResponse.isActive( definition.getIsActive() );
        reportDefinitionResponse.isScheduled( definition.getIsScheduled() );
        try {
            reportDefinitionResponse.name( objectMapper.writeValueAsString( definition.getName() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportDefinitionResponse.organizationId( definition.getOrganizationId() );
        try {
            reportDefinitionResponse.parametersJson( objectMapper.writeValueAsString( definition.getParametersJson() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinitionResponse.querySql( objectMapper.writeValueAsString( definition.getQuerySql() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportDefinitionResponse.scheduleCron( objectMapper.writeValueAsString( definition.getScheduleCron() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }

        return reportDefinitionResponse.build();
    }

    @Override
    public List<ReportDefinitionResponse> toResponseList(List<ReportDefinition> definitions) {
        if ( definitions == null ) {
            return null;
        }

        List<ReportDefinitionResponse> list = new ArrayList<ReportDefinitionResponse>( definitions.size() );
        for ( ReportDefinition reportDefinition : definitions ) {
            list.add( toResponse( reportDefinition ) );
        }

        return list;
    }

    @Override
    public ReportExecution toEntity(ReportExecutionRequest request) {
        if ( request == null ) {
            return null;
        }

        ReportExecution.ReportExecutionBuilder reportExecution = ReportExecution.builder();

        reportExecution.exportFormat( request.getExportFormat() );
        reportExecution.organizationId( request.getOrganizationId() );

        reportExecution.parametersJson( convertParametersToJson(request.getParameters()) );

        return reportExecution.build();
    }

    @Override
    public ReportExecutionResponse toResponse(ReportExecution execution) {
        if ( execution == null ) {
            return null;
        }

        ReportExecutionResponse.ReportExecutionResponseBuilder reportExecutionResponse = ReportExecutionResponse.builder();

        try {
            reportExecutionResponse.reportCode( objectMapper.writeValueAsString( executionReportDefinitionCode( execution ) ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        try {
            reportExecutionResponse.reportName( objectMapper.writeValueAsString( executionReportDefinitionName( execution ) ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportExecutionResponse.completedAt( execution.getCompletedAt() );
        try {
            reportExecutionResponse.errorMessage( objectMapper.writeValueAsString( execution.getErrorMessage() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportExecutionResponse.executedAt( execution.getExecutedAt() );
        reportExecutionResponse.executedBy( execution.getExecutedBy() );
        reportExecutionResponse.executionTimeMs( execution.getExecutionTimeMs() );
        reportExecutionResponse.exportFormat( execution.getExportFormat() );
        try {
            reportExecutionResponse.filePath( objectMapper.writeValueAsString( execution.getFilePath() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportExecutionResponse.fileSize( execution.getFileSize() );
        reportExecutionResponse.id( execution.getId() );
        reportExecutionResponse.organizationId( execution.getOrganizationId() );
        try {
            reportExecutionResponse.parametersJson( objectMapper.writeValueAsString( execution.getParametersJson() ) );
        }
        catch ( JsonProcessingException e ) {
            throw new RuntimeException( e );
        }
        reportExecutionResponse.rowCount( execution.getRowCount() );
        reportExecutionResponse.status( execution.getStatus() );

        reportExecutionResponse.downloadUrl( generateDownloadUrl(execution) );

        return reportExecutionResponse.build();
    }

    @Override
    public List<ReportExecutionResponse> toExecutionResponseList(List<ReportExecution> executions) {
        if ( executions == null ) {
            return null;
        }

        List<ReportExecutionResponse> list = new ArrayList<ReportExecutionResponse>( executions.size() );
        for ( ReportExecution reportExecution : executions ) {
            list.add( toResponse( reportExecution ) );
        }

        return list;
    }

    private String executionReportDefinitionCode(ReportExecution reportExecution) {
        if ( reportExecution == null ) {
            return null;
        }
        ReportDefinition reportDefinition = reportExecution.getReportDefinition();
        if ( reportDefinition == null ) {
            return null;
        }
        String code = reportDefinition.getCode();
        if ( code == null ) {
            return null;
        }
        return code;
    }

    private String executionReportDefinitionName(ReportExecution reportExecution) {
        if ( reportExecution == null ) {
            return null;
        }
        ReportDefinition reportDefinition = reportExecution.getReportDefinition();
        if ( reportDefinition == null ) {
            return null;
        }
        String name = reportDefinition.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }
}
