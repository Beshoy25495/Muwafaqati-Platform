package com.masaratx.report.dto;

import com.masaratx.report.entity.ReportDefinition;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDefinitionResponse {

    private Long id;

    private Long organizationId;

    private String code;

    private String name;

    private String description;

    private ReportDefinition.ReportCategory category;

    private ReportDefinition.DataSourceType dataSourceType;

    private String querySql;

    private String apiEndpoint;

    private String parametersJson;

    private String columnsJson;

    private String formattingJson;

    private Boolean isScheduled;

    private String scheduleCron;

    private ReportDefinition.ExportFormat defaultFormat;

    private Boolean isActive;

    private Long totalExecutions;
}

