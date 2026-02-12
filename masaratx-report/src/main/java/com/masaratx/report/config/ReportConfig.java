package com.masaratx.report.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for report service.
 */
@Configuration
@ConfigurationProperties(prefix = "masaratx.report")
@Getter
@Setter
public class ReportConfig {
    
    /**
     * Base directory for storing generated reports.
     */
    private String storagePath = "reports";
    
    /**
     * Maximum file size for reports (in MB).
     */
    private Long maxFileSizeMb = 100L;
    
    /**
     * Retention period for report files (in days).
     */
    private Integer retentionDays = 30;
}

