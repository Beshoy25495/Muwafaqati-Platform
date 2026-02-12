package com.masaratx.workflow.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Sandbox service for executing business logic in a controlled, isolated environment.
 * 
 * Functionality: Provides a secure execution environment for custom business logic with restrictions.
 * When: Called when workflow actions or steps need to execute custom business logic from businessLogicJson.
 * Where: Used by WorkflowActionDef and WorkflowStepDef to execute custom logic safely.
 * How: Executes JavaScript/Groovy scripts or HTTP calls within time limits, rate limits, and API restrictions.
 * 
 * Features:
 * - Time limit: Maximum execution time per script/call
 * - No DB direct access: Prevents direct database operations
 * - Whitelisted APIs: Only allows calls to approved endpoints
 * - Rate limit: Limits number of calls per time window
 * - Retry control: Configurable retry logic for failed operations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SandboxService {
    
    private final ObjectMapper objectMapper;
    private final ExecutorService executorService = Executors.newCachedThreadPool();
    
    // Rate limiting: track calls per organization
    private final Map<Long, RateLimiter> rateLimiters = new ConcurrentHashMap<>();
    
    // Whitelisted API endpoints (configured per organization or globally)
    private final Set<String> whitelistedApis = ConcurrentHashMap.newKeySet();
    
    // Default configuration
    private static final long DEFAULT_TIME_LIMIT_MS = 30000; // 30 seconds
    private static final int DEFAULT_RATE_LIMIT = 100; // 100 calls
    private static final Duration DEFAULT_RATE_WINDOW = Duration.ofMinutes(1);
    private static final int DEFAULT_MAX_RETRIES = 3;
    private static final long DEFAULT_RETRY_DELAY_MS = 1000; // 1 second
    
    /**
     * Executes business logic in sandbox environment.
     * 
     * @param businessLogicJson JSON configuration for the business logic
     * @param workflowData Current workflow data
     * @param organizationId Organization ID for rate limiting
     * @return Result of execution
     */
    public SandboxExecutionResult execute(String businessLogicJson, 
                                          String workflowData, 
                                          Long organizationId) {
        log.info("Executing business logic in sandbox for organization: {}", organizationId);
        
        try {
            // Parse business logic configuration
            BusinessLogicConfig config = parseBusinessLogicConfig(businessLogicJson);
            
            // Check rate limit
            checkRateLimit(organizationId, config);
            
            // Execute based on type
            SandboxExecutionResult result;
            
            switch (config.type.toLowerCase()) {
                case "http":
                case "api":
                    result = executeHttpCall(config, workflowData, organizationId);
                    break;
                
                case "script":
                case "javascript":
                case "groovy":
                    result = executeScript(config, workflowData, organizationId);
                    break;
                
                case "data_transform":
                case "transform":
                    result = executeDataTransform(config, workflowData, organizationId);
                    break;
                
                default:
                    throw new BusinessException(
                            "Unknown business logic type: " + config.type,
                            HttpStatus.BAD_REQUEST);
            }
            
            log.info("Business logic executed successfully for organization: {}", organizationId);
            return result;
            
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error executing business logic in sandbox", e);
            throw new BusinessException(
                    "Failed to execute business logic: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Parses business logic configuration from JSON.
     */
    private BusinessLogicConfig parseBusinessLogicConfig(String businessLogicJson) {
        try {
            Map<String, Object> config = objectMapper.readValue(businessLogicJson,
                    new TypeReference<Map<String, Object>>() {});
            
            BusinessLogicConfig logicConfig = new BusinessLogicConfig();
            logicConfig.type = (String) config.getOrDefault("type", "http");
            logicConfig.timeLimitMs = getLong(config, "timeLimitMs", DEFAULT_TIME_LIMIT_MS);
            logicConfig.maxRetries = getInt(config, "maxRetries", DEFAULT_MAX_RETRIES);
            logicConfig.retryDelayMs = getLong(config, "retryDelayMs", DEFAULT_RETRY_DELAY_MS);
            logicConfig.rateLimit = getInt(config, "rateLimit", DEFAULT_RATE_LIMIT);
            logicConfig.rateWindowMinutes = getInt(config, "rateWindowMinutes", 
                    (int) DEFAULT_RATE_WINDOW.toMinutes());
            
            // Type-specific configuration
            logicConfig.config = config;
            
            return logicConfig;
            
        } catch (Exception e) {
            log.error("Error parsing business logic configuration", e);
            throw new BusinessException(
                    "Invalid business logic configuration: " + e.getMessage(),
                    HttpStatus.BAD_REQUEST);
        }
    }
    
    /**
     * Executes an HTTP/API call with retry logic.
     */
    private SandboxExecutionResult executeHttpCall(BusinessLogicConfig config,
                                                   String workflowData,
                                                   Long organizationId) {
        @SuppressWarnings("unchecked")
        Map<String, Object> httpConfig = (Map<String, Object>) config.config.get("http");
        
        if (httpConfig == null) {
            throw new BusinessException("HTTP configuration not found", HttpStatus.BAD_REQUEST);
        }
        
        String url = (String) httpConfig.get("url");
        String method = (String) httpConfig.getOrDefault("method", "GET");
        Map<String, String> headers = getMap(httpConfig, "headers");
        Object body = httpConfig.get("body");
        
        // Validate URL is whitelisted
        validateWhitelistedApi(url, organizationId);
        
        // Execute with time limit and retry
        return executeWithRetry(() -> {
            return executeHttpCallWithTimeout(url, method, headers, body, workflowData, 
                    config.timeLimitMs);
        }, config.maxRetries, config.retryDelayMs);
    }
    
    /**
     * Executes HTTP call with timeout.
     */
    private SandboxExecutionResult executeHttpCallWithTimeout(String url,
                                                             String method,
                                                             Map<String, String> headers,
                                                             Object body,
                                                             String workflowData,
                                                             long timeoutMs) {
        Future<SandboxExecutionResult> future = executorService.submit(() -> {
            // TODO: Implement actual HTTP client call
            // For now, simulate the call
            log.debug("Executing HTTP call: {} {}", method, url);
            
            // Simulate processing time
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            // Return mock result
            SandboxExecutionResult result = new SandboxExecutionResult();
            result.success = true;
            result.data = Map.of(
                    "url", url,
                    "method", method,
                    "status", 200,
                    "message", "HTTP call executed successfully"
            );
            result.executionTimeMs = 100;
            
            return result;
        });
        
        try {
            return future.get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new BusinessException(
                    String.format("HTTP call exceeded time limit of %d ms", timeoutMs),
                    HttpStatus.REQUEST_TIMEOUT);
        } catch (Exception e) {
            throw new BusinessException(
                    "HTTP call failed: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Executes a script (JavaScript/Groovy) with time limit.
     */
    private SandboxExecutionResult executeScript(BusinessLogicConfig config,
                                                 String workflowData,
                                                 Long organizationId) {
        @SuppressWarnings("unchecked")
        Map<String, Object> scriptConfig = (Map<String, Object>) config.config.get("script");
        
        if (scriptConfig == null) {
            throw new BusinessException("Script configuration not found", HttpStatus.BAD_REQUEST);
        }
        
        String script = (String) scriptConfig.get("code");
        String language = (String) scriptConfig.getOrDefault("language", "javascript");
        
        // Execute with time limit
        Future<SandboxExecutionResult> future = executorService.submit(() -> {
            long startTime = System.currentTimeMillis();
            
            try {
                // TODO: Implement actual script execution using GraalVM or Groovy
                // For now, validate that script doesn't contain dangerous operations
                validateScriptSafety(script, language);
                
                // Simulate script execution
                log.debug("Executing {} script", language);
                
                // Parse workflow data
                Map<String, Object> data = workflowData != null && !workflowData.trim().isEmpty()
                        ? objectMapper.readValue(workflowData, new TypeReference<Map<String, Object>>() {})
                        : Collections.emptyMap();
                
                // TODO: Execute script with data context
                // For now, return mock result
                SandboxExecutionResult result = new SandboxExecutionResult();
                result.success = true;
                result.data = Map.of(
                        "message", "Script executed successfully",
                        "language", language
                );
                result.executionTimeMs = System.currentTimeMillis() - startTime;
                
                return result;
                
            } catch (Exception e) {
                SandboxExecutionResult result = new SandboxExecutionResult();
                result.success = false;
                result.error = e.getMessage();
                result.executionTimeMs = System.currentTimeMillis() - startTime;
                return result;
            }
        });
        
        try {
            return future.get(config.timeLimitMs, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new BusinessException(
                    String.format("Script execution exceeded time limit of %d ms", config.timeLimitMs),
                    HttpStatus.REQUEST_TIMEOUT);
        } catch (Exception e) {
            throw new BusinessException(
                    "Script execution failed: " + e.getMessage(),
                    HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Executes data transformation logic.
     */
    private SandboxExecutionResult executeDataTransform(BusinessLogicConfig config,
                                                        String workflowData,
                                                        Long organizationId) {
        @SuppressWarnings("unchecked")
        Map<String, Object> transformConfig = (Map<String, Object>) config.config.get("transform");
        
        if (transformConfig == null) {
            throw new BusinessException("Transform configuration not found", HttpStatus.BAD_REQUEST);
        }
        
        long startTime = System.currentTimeMillis();
        
        try {
            // Parse workflow data
            Map<String, Object> data = workflowData != null && !workflowData.trim().isEmpty()
                    ? objectMapper.readValue(workflowData, new TypeReference<Map<String, Object>>() {})
                    : Collections.emptyMap();
            
            // Apply transformations
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> transformations = 
                    (List<Map<String, Object>>) transformConfig.get("operations");
            
            Map<String, Object> resultData = new HashMap<>(data);
            
            if (transformations != null) {
                for (Map<String, Object> transform : transformations) {
                    String operation = (String) transform.get("operation");
                    String field = (String) transform.get("field");
                    Object value = transform.get("value");
                    
                    switch (operation.toLowerCase()) {
                        case "set":
                            setNestedField(resultData, field, value);
                            break;
                        case "remove":
                            removeNestedField(resultData, field);
                            break;
                        case "update":
                            updateNestedField(resultData, field, value);
                            break;
                        default:
                            log.warn("Unknown transform operation: {}", operation);
                    }
                }
            }
            
            SandboxExecutionResult result = new SandboxExecutionResult();
            result.success = true;
            result.data = resultData;
            result.executionTimeMs = System.currentTimeMillis() - startTime;
            
            return result;
            
        } catch (Exception e) {
            SandboxExecutionResult result = new SandboxExecutionResult();
            result.success = false;
            result.error = e.getMessage();
            result.executionTimeMs = System.currentTimeMillis() - startTime;
            return result;
        }
    }
    
    /**
     * Validates that script doesn't contain dangerous operations (no DB access, file system, etc.).
     */
    private void validateScriptSafety(String script, String language) {
        if (script == null || script.trim().isEmpty()) {
            throw new BusinessException("Script is empty", HttpStatus.BAD_REQUEST);
        }
        
        // List of dangerous patterns to block
        List<String> dangerousPatterns = Arrays.asList(
                "java.sql",           // Database access
                "javax.persistence",  // JPA
                "jakarta.persistence", // Jakarta Persistence
                "EntityManager",      // Entity manager
                "Session",            // Hibernate session
                "FileInputStream",    // File access
                "FileOutputStream",  // File access
                "Runtime.getRuntime", // Runtime execution
                "ProcessBuilder",     // Process execution
                "Class.forName",      // Class loading
                "System.exit",        // System exit
                "Thread.stop",        // Thread manipulation
                "Runtime.exec"        // Command execution
        );
        
        String scriptLower = script.toLowerCase();
        for (String pattern : dangerousPatterns) {
            if (scriptLower.contains(pattern.toLowerCase())) {
                throw new BusinessException(
                        "Script contains prohibited operation: " + pattern,
                        HttpStatus.BAD_REQUEST);
            }
        }
    }
    
    /**
     * Validates that API URL is whitelisted.
     */
    private void validateWhitelistedApi(String url, Long organizationId) {
        if (url == null || url.trim().isEmpty()) {
            throw new BusinessException("API URL is required", HttpStatus.BAD_REQUEST);
        }
        
        // TODO: Load whitelist from database or configuration per organization
        // For now, check against default whitelist
        if (whitelistedApis.isEmpty()) {
            // Initialize default whitelist
            whitelistedApis.add("https://api.example.com");
            whitelistedApis.add("https://webhook.site");
        }
        
        // Check if URL matches any whitelisted pattern
        boolean isWhitelisted = whitelistedApis.stream()
                .anyMatch(whitelisted -> url.startsWith(whitelisted) || 
                        url.matches(whitelisted.replace("*", ".*")));
        
        if (!isWhitelisted) {
            throw new BusinessException(
                    String.format("API URL is not whitelisted: %s", url),
                    HttpStatus.FORBIDDEN);
        }
    }
    
    /**
     * Checks rate limit for organization.
     */
    private void checkRateLimit(Long organizationId, BusinessLogicConfig config) {
        RateLimiter limiter = rateLimiters.computeIfAbsent(organizationId,
                id -> new RateLimiter(config.rateLimit, 
                        Duration.ofMinutes(config.rateWindowMinutes)));
        
        if (!limiter.tryAcquire()) {
            throw new BusinessException(
                    String.format("Rate limit exceeded: %d calls per %d minutes",
                            config.rateLimit, config.rateWindowMinutes),
                    HttpStatus.TOO_MANY_REQUESTS);
        }
    }
    
    /**
     * Executes operation with retry logic.
     */
    private SandboxExecutionResult executeWithRetry(RetryableOperation operation,
                                                    int maxRetries,
                                                    long retryDelayMs) {
        int attempt = 0;
        Exception lastException = null;
        
        while (attempt <= maxRetries) {
            try {
                return operation.execute();
            } catch (Exception e) {
                lastException = e;
                attempt++;
                
                if (attempt <= maxRetries) {
                    log.warn("Operation failed, retrying (attempt {}/{}): {}", 
                            attempt, maxRetries, e.getMessage());
                    
                    try {
                        Thread.sleep(retryDelayMs * attempt); // Exponential backoff
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new BusinessException("Operation interrupted", 
                                HttpStatus.INTERNAL_SERVER_ERROR);
                    }
                }
            }
        }
        
        // All retries exhausted
        throw new BusinessException(
                String.format("Operation failed after %d retries: %s",
                        maxRetries, lastException != null ? lastException.getMessage() : "Unknown error"),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Sets a nested field in a map (supports dot notation).
     */
    @SuppressWarnings("unchecked")
    private void setNestedField(Map<String, Object> data, String fieldPath, Object value) {
        String[] parts = fieldPath.split("\\.");
        Map<String, Object> current = data;
        
        for (int i = 0; i < parts.length - 1; i++) {
            current = (Map<String, Object>) current.computeIfAbsent(parts[i], 
                    k -> new HashMap<String, Object>());
        }
        
        current.put(parts[parts.length - 1], value);
    }
    
    /**
     * Removes a nested field from a map.
     */
    @SuppressWarnings("unchecked")
    private void removeNestedField(Map<String, Object> data, String fieldPath) {
        String[] parts = fieldPath.split("\\.");
        Map<String, Object> current = data;
        
        for (int i = 0; i < parts.length - 1; i++) {
            Object next = current.get(parts[i]);
            if (next instanceof Map) {
                current = (Map<String, Object>) next;
            } else {
                return; // Field path doesn't exist
            }
        }
        
        current.remove(parts[parts.length - 1]);
    }
    
    /**
     * Updates a nested field in a map.
     */
    @SuppressWarnings("unchecked")
    private void updateNestedField(Map<String, Object> data, String fieldPath, Object value) {
        String[] parts = fieldPath.split("\\.");
        Map<String, Object> current = data;
        
        for (int i = 0; i < parts.length - 1; i++) {
            Object next = current.get(parts[i]);
            if (next instanceof Map) {
                current = (Map<String, Object>) next;
            } else {
                return; // Field path doesn't exist
            }
        }
        
        if (current.containsKey(parts[parts.length - 1])) {
            current.put(parts[parts.length - 1], value);
        }
    }
    
    // Helper methods
    private Long getLong(Map<String, Object> map, String key, Long defaultValue) {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return defaultValue;
    }
    
    private Integer getInt(Map<String, Object> map, String key, Integer defaultValue) {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return defaultValue;
    }
    
    @SuppressWarnings("unchecked")
    private Map<String, String> getMap(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value instanceof Map) {
            Map<String, Object> rawMap = (Map<String, Object>) value;
            Map<String, String> result = new HashMap<>();
            rawMap.forEach((k, v) -> result.put(k, v != null ? v.toString() : null));
            return result;
        }
        return Collections.emptyMap();
    }
    
    /**
     * Rate limiter implementation using token bucket algorithm.
     */
    private static class RateLimiter {
        private final int maxTokens;
        private final Duration window;
        private final AtomicInteger tokens;
        private final AtomicLong lastRefill;
        
        public RateLimiter(int maxTokens, Duration window) {
            this.maxTokens = maxTokens;
            this.window = window;
            this.tokens = new AtomicInteger(maxTokens);
            this.lastRefill = new AtomicLong(System.currentTimeMillis());
        }
        
        public boolean tryAcquire() {
            refill();
            return tokens.getAndDecrement() > 0;
        }
        
        private void refill() {
            long now = System.currentTimeMillis();
            long lastRefillTime = lastRefill.get();
            long elapsed = now - lastRefillTime;
            
            if (elapsed >= window.toMillis()) {
                int tokensToAdd = (int) (elapsed / window.toMillis()) * maxTokens;
                tokens.set(Math.min(maxTokens, tokens.get() + tokensToAdd));
                lastRefill.set(now);
            }
        }
    }
    
    /**
     * Business logic configuration.
     */
    private static class BusinessLogicConfig {
        String type;
        long timeLimitMs;
        int maxRetries;
        long retryDelayMs;
        int rateLimit;
        int rateWindowMinutes;
        Map<String, Object> config;
    }
    
    /**
     * Sandbox execution result.
     */
    public static class SandboxExecutionResult {
        public boolean success;
        public Map<String, Object> data;
        public String error;
        public long executionTimeMs;
    }
    
    /**
     * Functional interface for retryable operations.
     */
    @FunctionalInterface
    private interface RetryableOperation {
        SandboxExecutionResult execute() throws Exception;
    }
}

