package com.masaratx.audit.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.audit.config.AuditProperties;
import com.masaratx.audit.dto.AuditLogRequest;
import com.masaratx.audit.entity.AuditLog.ActionType;
import com.masaratx.audit.service.AuditService;
import com.masaratx.audit.util.DeviceInfoExtractor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StreamUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Interceptor to capture HTTP requests and responses for audit logging
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuditInterceptor implements HandlerInterceptor {
    
    private static final String START_TIME_ATTRIBUTE = "audit.startTime";
    private static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    private static final String CORRELATION_ID_ATTRIBUTE = "audit.correlationId";
    
    private final AuditService auditService;
    private final AuditProperties auditProperties;
    private final ObjectMapper objectMapper;
    
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!auditProperties.isEnabled() || !auditProperties.isHttpAuditEnabled()) {
            return true;
        }
        
        // Check if path should be excluded
        if (shouldExcludePath(request.getRequestURI())) {
            return true;
        }
        
        // Check if method should be excluded
        if (shouldExcludeMethod(request.getMethod())) {
            return true;
        }
        
        // Store start time for duration calculation
        request.setAttribute(START_TIME_ATTRIBUTE, System.currentTimeMillis());
        
        // Get or generate correlation ID
        String correlationId = getCorrelationId(request);
        request.setAttribute(CORRELATION_ID_ATTRIBUTE, correlationId);
        
        // Add correlation ID to response headers
        response.setHeader(CORRELATION_ID_HEADER, correlationId);
        
        return true;
    }
    
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        if (!auditProperties.isEnabled() || !auditProperties.isHttpAuditEnabled()) {
            return;
        }
        
        // Check if path should be excluded
        if (shouldExcludePath(request.getRequestURI())) {
            return;
        }
        
        // Check if method should be excluded
        if (shouldExcludeMethod(request.getMethod())) {
            return;
        }
        
        // Check if status code should be excluded
        if (shouldExcludeStatusCode(response.getStatus())) {
            return;
        }
        
        try {
            Long startTime = (Long) request.getAttribute(START_TIME_ATTRIBUTE);
            long durationMs = startTime != null ? System.currentTimeMillis() - startTime : 0;
            
            String correlationId = (String) request.getAttribute(CORRELATION_ID_ATTRIBUTE);
            
            // Build audit log request
            AuditLogRequest auditRequest = buildAuditLogRequest(request, response, ex, durationMs, correlationId);
            
            // Log asynchronously if enabled, otherwise synchronously
            if (auditProperties.isAsyncEnabled()) {
                auditService.logAsync(auditRequest);
            } else {
                auditService.log(auditRequest);
            }
        } catch (Exception e) {
            log.error("Error in audit interceptor", e);
            // Don't throw exception to avoid breaking the request flow
        }
    }
    
    /**
     * Build audit log request from HTTP request and response
     */
    private AuditLogRequest buildAuditLogRequest(HttpServletRequest request, 
                                                 HttpServletResponse response,
                                                 Exception ex,
                                                 long durationMs,
                                                 String correlationId) {
        AuditLogRequest.AuditLogRequestBuilder builder = AuditLogRequest.builder()
                .actionType(ActionType.HTTP_REQUEST)
                .httpMethod(request.getMethod())
                .requestUrl(buildRequestUrl(request))
                .requestPath(request.getRequestURI())
                .requestQueryString(request.getQueryString())
                .ipAddress(getClientIpAddress(request))
                .userAgent(request.getHeader("User-Agent"))
                .sessionId(request.getSession(false) != null ? request.getSession().getId() : null)
                .correlationId(correlationId)
                .durationMs(durationMs)
                .responseStatus(response.getStatus());
        
        // Extract device information from User-Agent
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null && !userAgent.isEmpty()) {
            builder.deviceType(DeviceInfoExtractor.extractDeviceType(userAgent))
                   .deviceName(DeviceInfoExtractor.extractDeviceName(userAgent));
        }
        
        // Extract user and branch from request (adjust based on your authentication mechanism)
        Long userId = extractUserId(request);
        Long branchId = extractBranchId(request);
        builder.userId(userId).branchId(branchId);
        
        // Request body
        if (auditProperties.isRequestBodyEnabled()) {
            String requestBody = getRequestBody(request);
            if (requestBody != null && requestBody.length() <= auditProperties.getMaxBodySize()) {
                builder.requestBody(requestBody);
            } else if (requestBody != null) {
                builder.requestBody(requestBody.substring(0, (int) auditProperties.getMaxBodySize()) + "... [TRUNCATED]");
            }
        }
        
        // Request headers
        if (auditProperties.isRequestHeadersEnabled()) {
            Map<String, String> requestHeaders = getRequestHeaders(request);
            builder.requestHeaders(requestHeaders);
        }
        
        // Response body
        if (auditProperties.isResponseBodyEnabled()) {
            String responseBody = getResponseBody(response);
            if (responseBody != null && responseBody.length() <= auditProperties.getMaxBodySize()) {
                builder.responseBody(responseBody);
            } else if (responseBody != null) {
                builder.responseBody(responseBody.substring(0, (int) auditProperties.getMaxBodySize()) + "... [TRUNCATED]");
            }
        }
        
        // Response headers
        if (auditProperties.isResponseHeadersEnabled()) {
            Map<String, String> responseHeaders = getResponseHeaders(response);
            builder.responseHeaders(responseHeaders);
        }
        
        // Error information
        if (ex != null) {
            builder.errorMessage(ex.getMessage())
                   .errorStackTrace(getStackTrace(ex));
        }
        
        return builder.build();
    }
    
    /**
     * Get request body from request
     */
    private String getRequestBody(HttpServletRequest request) {
        try {
            if (request instanceof ContentCachingRequestWrapper) {
                ContentCachingRequestWrapper wrapper = (ContentCachingRequestWrapper) request;
                byte[] content = wrapper.getContentAsByteArray();
                if (content.length > 0) {
                    return new String(content, StandardCharsets.UTF_8);
                }
            }
        } catch (Exception e) {
            log.debug("Error reading request body", e);
        }
        return null;
    }
    
    /**
     * Get response body from response
     */
    private String getResponseBody(HttpServletResponse response) {
        try {
            if (response instanceof ContentCachingResponseWrapper) {
                ContentCachingResponseWrapper wrapper = (ContentCachingResponseWrapper) response;
                byte[] content = wrapper.getContentAsByteArray();
                if (content.length > 0) {
                    return new String(content, StandardCharsets.UTF_8);
                }
            }
        } catch (Exception e) {
            log.debug("Error reading response body", e);
        }
        return null;
    }
    
    /**
     * Get request headers (excluding sensitive headers)
     */
    private Map<String, String> getRequestHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>();
        Enumeration<String> headerNames = request.getHeaderNames();
        
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            if (!shouldExcludeHeader(headerName)) {
                headers.put(headerName, request.getHeader(headerName));
            }
        }
        
        return headers;
    }
    
    /**
     * Get response headers (excluding sensitive headers)
     */
    private Map<String, String> getResponseHeaders(HttpServletResponse response) {
        Map<String, String> headers = new HashMap<>();
        Collection<String> headerNames = response.getHeaderNames();
        
        for (String headerName : headerNames) {
            if (!shouldExcludeHeader(headerName)) {
                headers.put(headerName, response.getHeader(headerName));
            }
        }
        
        return headers;
    }
    
    /**
     * Build full request URL
     */
    private String buildRequestUrl(HttpServletRequest request) {
        StringBuilder url = new StringBuilder();
        url.append(request.getScheme()).append("://")
           .append(request.getServerName());
        
        if (request.getServerPort() != 80 && request.getServerPort() != 443) {
            url.append(":").append(request.getServerPort());
        }
        
        url.append(request.getRequestURI());
        
        if (request.getQueryString() != null) {
            url.append("?").append(request.getQueryString());
        }
        
        return url.toString();
    }
    
    /**
     * Get client IP address
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // Handle multiple IPs (X-Forwarded-For can contain multiple IPs)
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }
    
    /**
     * Get correlation ID from request or generate new one
     */
    private String getCorrelationId(HttpServletRequest request) {
        String correlationId = request.getHeader(CORRELATION_ID_HEADER);
        if (correlationId == null || correlationId.isEmpty()) {
            correlationId = UUID.randomUUID().toString();
        }
        return correlationId;
    }
    
    /**
     * Extract user ID from request (adjust based on your authentication mechanism)
     */
    private Long extractUserId(HttpServletRequest request) {
        // TODO: Implement based on your authentication mechanism
        // Example: return (Long) request.getAttribute("userId");
        return null;
    }
    
    /**
     * Extract branch ID from request (adjust based on your authentication mechanism)
     */
    private Long extractBranchId(HttpServletRequest request) {
        // TODO: Implement based on your authentication mechanism
        // Example: return (Long) request.getAttribute("branchId");
        return null;
    }
    
    /**
     * Get stack trace as string
     */
    private String getStackTrace(Exception ex) {
        java.io.StringWriter sw = new java.io.StringWriter();
        java.io.PrintWriter pw = new java.io.PrintWriter(sw);
        ex.printStackTrace(pw);
        return sw.toString();
    }
    
    /**
     * Check if path should be excluded
     */
    private boolean shouldExcludePath(String path) {
        return auditProperties.getExcludePaths().stream()
                .anyMatch(excludePath -> path.matches(excludePath) || path.startsWith(excludePath));
    }
    
    /**
     * Check if HTTP method should be excluded
     */
    private boolean shouldExcludeMethod(String method) {
        return auditProperties.getExcludeMethods().contains(method);
    }
    
    /**
     * Check if status code should be excluded
     */
    private boolean shouldExcludeStatusCode(int statusCode) {
        return auditProperties.getExcludeStatusCodes().contains(statusCode);
    }
    
    /**
     * Check if header should be excluded
     */
    private boolean shouldExcludeHeader(String headerName) {
        return auditProperties.getExcludeHeaders().stream()
                .anyMatch(excludeHeader -> headerName.equalsIgnoreCase(excludeHeader));
    }
}

