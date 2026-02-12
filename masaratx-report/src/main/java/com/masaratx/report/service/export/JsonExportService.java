package com.masaratx.report.service.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.report.entity.ReportDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON export service.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class JsonExportService implements ReportExportService {

    private final ObjectMapper objectMapper;

    @Override
    public Resource export(ReportDefinition reportDefinition, List<Map<String, Object>> data,
                          Map<String, Object> parameters) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            
            Map<String, Object> jsonReport = new HashMap<>();
            jsonReport.put("reportCode", reportDefinition.getCode());
            jsonReport.put("reportName", reportDefinition.getName());
            jsonReport.put("description", reportDefinition.getDescription());
            jsonReport.put("generatedAt", java.time.LocalDateTime.now().toString());
            jsonReport.put("parameters", parameters);
            jsonReport.put("data", data);
            jsonReport.put("totalRows", data.size());
            
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(outputStream, jsonReport);
            
            return new ByteArrayResource(outputStream.toByteArray());
            
        } catch (IOException e) {
            log.error("Error exporting to JSON", e);
            throw new RuntimeException("Failed to export report to JSON", e);
        }
    }
    
    @Override
    public String getFileExtension() {
        return "json";
    }
    
    @Override
    public String getContentType() {
        return "application/json";
    }
    
    @Override
    public boolean supports(ReportDefinition.ExportFormat format) {
        return format == ReportDefinition.ExportFormat.JSON;
    }
}

