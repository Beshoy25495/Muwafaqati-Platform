package com.masaratx.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * Response containing report data (for JSON format or preview).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportDataResponse {
    
    private String reportCode;
    
    private String reportName;
    
    private List<String> headers;
    
    private List<Map<String, Object>> data;
    
    private Integer totalRows;
    
    private Map<String, Object> metadata; // Additional metadata (totals, summaries, etc.)
}

