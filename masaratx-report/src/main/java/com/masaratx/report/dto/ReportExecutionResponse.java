package com.masaratx.report.dto;

import com.masaratx.report.entity.ReportDefinition;
import com.masaratx.report.entity.ReportExecution;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportExecutionResponse {
    
    private Long id;
    
    private Long reportDefinitionId;
    
    private String reportCode;
    
    private String reportName;
    
    private Long organizationId;
    
    private ReportExecution.ExecutionStatus status;
    
    private ReportDefinition.ExportFormat exportFormat;
    
    private String parametersJson;
    
    private String filePath;
    
    private Long fileSize;
    
    private Integer rowCount;
    
    private Long executedBy;
    
    private LocalDateTime executedAt;
    
    private LocalDateTime completedAt;
    
    private String errorMessage;
    
    private Long executionTimeMs;
    
    private String downloadUrl; // URL to download the report
}

