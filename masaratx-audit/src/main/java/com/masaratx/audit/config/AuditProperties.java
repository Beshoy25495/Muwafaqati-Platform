package com.masaratx.audit.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Configuration properties for audit service
 */
@Data
@Component
@ConfigurationProperties(prefix = "masaratx.audit")
public class AuditProperties {
    
    /**
     * Enable or disable audit logging globally
     */
    private boolean enabled = true;
    
    /**
     * Enable or disable HTTP request/response auditing
     */
    private boolean httpAuditEnabled = true;
    
    /**
     * Enable or disable request body auditing
     */
    private boolean requestBodyEnabled = true;
    
    /**
     * Enable or disable response body auditing
     */
    private boolean responseBodyEnabled = true;
    
    /**
     * Enable or disable request headers auditing
     */
    private boolean requestHeadersEnabled = true;
    
    /**
     * Enable or disable response headers auditing
     */
    private boolean responseHeadersEnabled = true;
    
    /**
     * Maximum size of request/response body to audit (in bytes)
     * Bodies larger than this will be truncated
     */
    private long maxBodySize = 1024 * 1024; // 1MB default
    
    /**
     * Paths to exclude from auditing
     */
    private List<String> excludePaths = new ArrayList<>();
    
    /**
     * HTTP methods to exclude from auditing
     */
    private List<String> excludeMethods = new ArrayList<>();
    
    /**
     * Response status codes to exclude from auditing
     */
    private List<Integer> excludeStatusCodes = new ArrayList<>();
    
    /**
     * Headers to exclude from auditing (sensitive headers like Authorization)
     */
    private List<String> excludeHeaders = new ArrayList<>();
    
    /**
     * Enable async audit logging
     */
    private boolean asyncEnabled = true;
    
    /**
     * Async executor thread pool size
     */
    private int asyncThreadPoolSize = 5;
}

