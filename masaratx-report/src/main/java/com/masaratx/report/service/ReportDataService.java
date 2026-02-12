package com.masaratx.report.service;

import com.masaratx.report.entity.ReportDefinition;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service for fetching report data from various sources.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ReportDataService {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Fetch report data based on the report definition.
     */
    @Transactional(readOnly = true)
    public List<Map<String, Object>> fetchReportData(ReportDefinition reportDefinition,
                                                     Map<String, Object> parameters) {
        log.info("Fetching data for report: {}", reportDefinition.getCode());

        switch (reportDefinition.getDataSourceType()) {
            case SQL:
                return fetchFromSql(reportDefinition, parameters);
            case REST_API:
                return fetchFromApi(reportDefinition, parameters);
            case CUSTOM:
                return fetchFromCustom(reportDefinition, parameters);
            default:
                throw new IllegalArgumentException("Unsupported data source type: " +
                        reportDefinition.getDataSourceType());
        }
    }

    private List<Map<String, Object>> fetchFromSql(ReportDefinition reportDefinition,
                                                   Map<String, Object> parameters) {
        String sql = reportDefinition.getQuerySql();

        if (sql == null || sql.trim().isEmpty()) {
            log.warn("SQL query is empty for report: {}", reportDefinition.getCode());
            return new ArrayList<>();
        }

        // Replace parameters in SQL (simple parameter replacement)
        if (parameters != null && !parameters.isEmpty()) {
            for (Map.Entry<String, Object> entry : parameters.entrySet()) {
                sql = sql.replace(":" + entry.getKey(), entry.getValue().toString());
            }
        }

        try {
            List<Map<String, Object>> results = jdbcTemplate.queryForList(sql);
            log.info("Fetched {} rows for report: {}", results.size(), reportDefinition.getCode());
            return results;
        } catch (Exception e) {
            log.error("Error executing SQL query for report: {}", reportDefinition.getCode(), e);
            throw new RuntimeException("Failed to fetch report data: " + e.getMessage(), e);
        }
    }

    private List<Map<String, Object>> fetchFromApi(ReportDefinition reportDefinition,
                                                   Map<String, Object> parameters) {
        // TODO: Implement REST API data fetching
        log.warn("REST API data source not yet implemented for report: {}", reportDefinition.getCode());
        return new ArrayList<>();
    }

    private List<Map<String, Object>> fetchFromCustom(ReportDefinition reportDefinition,
                                                      Map<String, Object> parameters) {
        // TODO: Implement custom data source (e.g., Elasticsearch, Kafka)
        log.warn("Custom data source not yet implemented for report: {}", reportDefinition.getCode());
        return new ArrayList<>();
    }
}

