package com.masaratx.report.service.export;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.masaratx.report.entity.ReportDefinition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * PDF export service using iText7.
 */
@Service
@Slf4j
public class PdfExportService implements ReportExportService {

    @Override
    public Resource export(ReportDefinition reportDefinition, List<Map<String, Object>> data,
                          Map<String, Object> parameters) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             PdfWriter writer = new PdfWriter(outputStream);
             PdfDocument pdf = new PdfDocument(writer);
             Document document = new Document(pdf)) {
            
            // Add title
            Paragraph title = new Paragraph(reportDefinition.getName())
                    .setFontSize(18)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER)
                    .setMarginBottom(20);
            document.add(title);
            
            // Add description if available
            if (reportDefinition.getDescription() != null && !reportDefinition.getDescription().isEmpty()) {
                Paragraph description = new Paragraph(reportDefinition.getDescription())
                        .setFontSize(10)
                        .setTextAlignment(TextAlignment.CENTER)
                        .setMarginBottom(20);
                document.add(description);
            }
            
            // Create table
            if (!data.isEmpty()) {
                String[] headers = data.get(0).keySet().toArray(new String[0]);
                Table table = new Table(UnitValue.createPercentArray(headers.length))
                        .useAllAvailableWidth()
                        .setMarginTop(20);
                
                // Add header row
                for (String header : headers) {
                    table.addHeaderCell(new Paragraph(header)
                            .setBold()
                            .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                            .setPadding(5));
                }
                
                // Add data rows
                for (Map<String, Object> row : data) {
                    for (String header : headers) {
                        Object value = row.get(header);
                        table.addCell(new Paragraph(value != null ? value.toString() : "")
                                .setPadding(5));
                    }
                }
                
                document.add(table);
            }
            
            document.close();
            return new ByteArrayResource(outputStream.toByteArray());
            
        } catch (IOException e) {
            log.error("Error exporting to PDF", e);
            throw new RuntimeException("Failed to export report to PDF", e);
        }
    }
    
    @Override
    public String getFileExtension() {
        return "pdf";
    }
    
    @Override
    public String getContentType() {
        return "application/pdf";
    }
    
    @Override
    public boolean supports(ReportDefinition.ExportFormat format) {
        return format == ReportDefinition.ExportFormat.PDF;
    }
}

