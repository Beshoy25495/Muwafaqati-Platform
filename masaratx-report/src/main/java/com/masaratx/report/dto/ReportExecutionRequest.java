package com.masaratx.report.dto;

import com.masaratx.report.entity.ReportDefinition;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportExecutionRequest {
    
    @NotNull(message = "Report definition ID is required")
    private Long reportDefinitionId;
    
    @NotNull(message = "Organization ID is required")
    private Long organizationId;
    
    private ReportDefinition.ExportFormat exportFormat;
    
    private Map<String, Object> parameters; // Report parameters/filters
}

