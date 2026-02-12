package com.masaratx.infrastructure.idempotency.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.common.dto.BaseResponse;
import com.masaratx.infrastructure.idempotency.annotation.Idempotent;
import com.masaratx.infrastructure.idempotency.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

/**
 * Interceptor to handle idempotency for HTTP requests.
 * Checks for idempotency key in request header and returns cached response if found.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class IdempotencyInterceptor implements HandlerInterceptor {

    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        // Only process if handler is a method with @Idempotent annotation
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        HandlerMethod handlerMethod = (HandlerMethod) handler;
        Idempotent idempotent = handlerMethod.getMethodAnnotation(Idempotent.class);

        if (idempotent == null) {
            // Check class-level annotation
            idempotent = handlerMethod.getBeanType().getAnnotation(Idempotent.class);
        }

        if (idempotent == null) {
            return true; // No idempotency required
        }

        // Get idempotency key from header
        String idempotencyKey = request.getHeader(idempotent.headerName());
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            log.warn("Idempotent endpoint called without idempotency key: {}", request.getRequestURI());
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            response.setContentType("application/json");
            response.getWriter().write(objectMapper.writeValueAsString(
                    BaseResponse.error("Idempotency-Key header is required")));
            return false;
        }

        // Get organization ID from request (you may need to adjust this based on your auth mechanism)
        Long organizationId = extractOrganizationId(request);
        if (organizationId == null) {
            log.warn("Cannot extract organization ID from request");
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            return false;
        }

        // Read request body for hashing (only if body exists and we need to include it)
        String requestBody = "";
        if (idempotent.includeBody() && request.getContentLength() > 0) {
            // Use ContentCachingRequestWrapper if available, otherwise read directly
            if (request instanceof ContentCachingRequestWrapper cachedRequest) {
                byte[] content = cachedRequest.getContentAsByteArray();
                if (content.length > 0) {
                    requestBody = new String(content, StandardCharsets.UTF_8);
                }
            } else {
                // For non-cached requests, we'll hash empty string to avoid consuming the stream
                // The aspect will handle the actual body hashing after the request is processed
                requestBody = "";
            }
        }

        // Generate request hash
        String requestHash = idempotencyService.hashRequest(requestBody);

        // Check for existing idempotency key
        Optional<IdempotencyService.IdempotencyResponse> cachedResponse =
                idempotencyService.checkIdempotency(
                        idempotencyKey,
                        organizationId,
                        requestHash,
                        request.getMethod(),
                        request.getRequestURI());

        if (cachedResponse.isPresent()) {
            // Return cached response
            IdempotencyService.IdempotencyResponse cached = cachedResponse.get();
            response.setStatus(cached.getStatus());
            response.setContentType("application/json");
            response.getWriter().write(cached.getBody());
            log.info("Returning cached response for idempotency key: {}", idempotencyKey);
            return false; // Stop further processing
        }

        // Store idempotency key in request attribute for post-processing
        request.setAttribute("idempotency_key", idempotencyKey);
        request.setAttribute("idempotency_org_id", organizationId);
        request.setAttribute("idempotency_request_hash", requestHash);
        request.setAttribute("idempotency_expiry_hours", idempotent.expiryHours());
        request.setAttribute("idempotency_http_method", request.getMethod());
        request.setAttribute("idempotency_request_path", request.getRequestURI());

        return true; // Continue processing
    }

    // Removed readRequestBody method - using ContentCachingRequestWrapper instead

    private Long extractOrganizationId(HttpServletRequest request) {
        // TODO: Extract from JWT token, session, or other authentication mechanism
        // For now, return a placeholder - you'll need to implement based on your auth system
        String orgIdHeader = request.getHeader("X-Organization-Id");
        if (orgIdHeader != null) {
            try {
                return Long.parseLong(orgIdHeader);
            } catch (NumberFormatException e) {
                log.warn("Invalid organization ID in header: {}", orgIdHeader);
            }
        }
        return null;
    }
}

