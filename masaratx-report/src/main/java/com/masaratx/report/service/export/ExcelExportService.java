package com.masaratx.report.service.export;

import com.masaratx.report.entity.ReportDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Excel export service using Apache POI.
 */
@Service
@Slf4j
public class ExcelExportService implements ReportExportService {

    @Override
    public Resource export(ReportDefinition reportDefinition, List<Map<String, Object>> data,
                          Map<String, Object> parameters) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(reportDefinition.getName());
            
            // Create header style
            CellStyle headerStyle = createHeaderStyle(workbook);
            CellStyle dataStyle = createDataStyle(workbook);
            
            // Create header row
            if (!data.isEmpty()) {
                Row headerRow = sheet.createRow(0);
                int colIndex = 0;
                for (String key : data.get(0).keySet()) {
                    Cell cell = headerRow.createCell(colIndex++);
                    cell.setCellValue(key);
                    cell.setCellStyle(headerStyle);
                }
                
                // Create data rows
                int rowIndex = 1;
                for (Map<String, Object> row : data) {
                    Row dataRow = sheet.createRow(rowIndex++);
                    colIndex = 0;
                    for (String key : data.get(0).keySet()) {
                        Cell cell = dataRow.createCell(colIndex++);
                        Object value = row.get(key);
                        setCellValue(cell, value);
                        cell.setCellStyle(dataStyle);
                    }
                }
                
                // Auto-size columns
                for (int i = 0; i < data.get(0).keySet().size(); i++) {
                    sheet.autoSizeColumn(i);
                }
            }
            
            // Write to byte array
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            
            return new ByteArrayResource(outputStream.toByteArray());
            
        } catch (IOException e) {
            log.error("Error exporting to Excel", e);
            throw new RuntimeException("Failed to export report to Excel", e);
        }
    }
    
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setAlignment(HorizontalAlignment.CENTER);
        return style;
    }
    
    private CellStyle createDataStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }
    
    private void setCellValue(Cell cell, Object value) {
        if (value == null) {
            cell.setCellValue("");
        } else if (value instanceof Number) {
            cell.setCellValue(((Number) value).doubleValue());
        } else if (value instanceof Boolean) {
            cell.setCellValue((Boolean) value);
        } else {
            cell.setCellValue(value.toString());
        }
    }
    
    @Override
    public String getFileExtension() {
        return "xlsx";
    }
    
    @Override
    public String getContentType() {
        return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    }
    
    @Override
    public boolean supports(ReportDefinition.ExportFormat format) {
        return format == ReportDefinition.ExportFormat.EXCEL;
    }
}

