package com.masaratx.report.dto;

import com.masaratx.report.entity.ReportDefinition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDefinitionRequest {
    
    @NotBlank(message = "Report code is required")
    private String code;
    
    @NotBlank(message = "Report name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Category is required")
    private ReportDefinition.ReportCategory category;
    
    @NotNull(message = "Data source type is required")
    private ReportDefinition.DataSourceType dataSourceType;
    
    private String querySql;
    
    private String apiEndpoint;
    
    private String parametersJson; // JSON string
    
    private String columnsJson; // JSON string
    
    private String formattingJson; // JSON string
    
    private Boolean isScheduled;
    
    private String scheduleCron;
    
    private ReportDefinition.ExportFormat defaultFormat;
}

