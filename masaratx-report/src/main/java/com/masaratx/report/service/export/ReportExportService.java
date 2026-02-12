package com.masaratx.report.service.export;

import com.masaratx.report.entity.ReportDefinition;
import org.springframework.core.io.Resource;

import java.util.List;
import java.util.Map;

/**
 * Interface for report export services.
 * Implementations handle different export formats (PDF, Excel, CSV).
 */
public interface ReportExportService {

    /**
     * Export report data to a file.
     *
     * @param reportDefinition The report definition
     * @param data The report data (list of rows)
     * @param parameters Parameters used for the report
     * @return Resource containing the exported file
     */
    Resource export(ReportDefinition reportDefinition, List<Map<String, Object>> data,
                   Map<String, Object> parameters);

    /**
     * Get the file extension for this export format.
     */
    String getFileExtension();

    /**
     * Get the content type for this export format.
     */
    String getContentType();

    /**
     * Check if this service supports the given export format.
     */
    boolean supports(ReportDefinition.ExportFormat format);
}

