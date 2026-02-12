package com.masaratx.report.service.export;

import com.masaratx.report.entity.ReportDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * CSV export service.
 */
@Service
@Slf4j
public class CsvExportService implements ReportExportService {

    @Override
    public Resource export(ReportDefinition reportDefinition, List<Map<String, Object>> data,
                          Map<String, Object> parameters) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             PrintWriter writer = new PrintWriter(outputStream, true, StandardCharsets.UTF_8)) {
            
            if (!data.isEmpty()) {
                // Write header
                String[] headers = data.get(0).keySet().toArray(new String[0]);
                writer.println(String.join(",", escapeCsvValues(headers)));
                
                // Write data rows
                for (Map<String, Object> row : data) {
                    String[] values = new String[headers.length];
                    for (int i = 0; i < headers.length; i++) {
                        Object value = row.get(headers[i]);
                        values[i] = value != null ? value.toString() : "";
                    }
                    writer.println(String.join(",", escapeCsvValues(values)));
                }
            }
            
            return new ByteArrayResource(outputStream.toByteArray());
            
        } catch (IOException e) {
            log.error("Error exporting to CSV", e);
            throw new RuntimeException("Failed to export report to CSV", e);
        }
    }
    
    private String[] escapeCsvValues(String[] values) {
        String[] escaped = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            String value = values[i];
            if (value == null) {
                escaped[i] = "";
            } else if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
                escaped[i] = "\"" + value.replace("\"", "\"\"") + "\"";
            } else {
                escaped[i] = value;
            }
        }
        return escaped;
    }
    
    @Override
    public String getFileExtension() {
        return "csv";
    }
    
    @Override
    public String getContentType() {
        return "text/csv";
    }
    
    @Override
    public boolean supports(ReportDefinition.ExportFormat format) {
        return format == ReportDefinition.ExportFormat.CSV;
    }
}

