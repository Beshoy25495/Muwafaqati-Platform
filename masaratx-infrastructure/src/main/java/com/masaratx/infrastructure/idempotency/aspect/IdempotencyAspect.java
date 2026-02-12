package com.masaratx.infrastructure.idempotency.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.masaratx.infrastructure.idempotency.annotation.Idempotent;
import com.masaratx.infrastructure.idempotency.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.nio.charset.StandardCharsets;

/**
 * Aspect to store idempotency key and response after successful request processing.
 * This runs after the controller method executes successfully.
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class IdempotencyAspect {

    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    @Around("@annotation(com.masaratx.infrastructure.idempotency.annotation.Idempotent) || " +
           "@within(com.masaratx.infrastructure.idempotency.annotation.Idempotent)")
    public Object handleIdempotency(ProceedingJoinPoint joinPoint) throws Throwable {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes == null) {
            return joinPoint.proceed();
        }

        HttpServletRequest request = attributes.getRequest();

        // Get idempotency info from request attributes (set by interceptor)
        String idempotencyKey = (String) request.getAttribute("idempotency_key");
        if (idempotencyKey == null) {
            return joinPoint.proceed(); // No idempotency key, proceed normally
        }

        Long organizationId = (Long) request.getAttribute("idempotency_org_id");
        Integer expiryHours = (Integer) request.getAttribute("idempotency_expiry_hours");
        String httpMethod = (String) request.getAttribute("idempotency_http_method");
        String requestPath = (String) request.getAttribute("idempotency_request_path");

        // Get annotation to check if we should include body
        Idempotent idempotent = getAnnotation(joinPoint);
        boolean includeBody = idempotent != null && idempotent.includeBody();

        // Calculate request hash from cached body if available
        String requestHash;
        if (includeBody && request instanceof ContentCachingRequestWrapper) {
            ContentCachingRequestWrapper cachedRequest = (ContentCachingRequestWrapper) request;
            byte[] content = cachedRequest.getContentAsByteArray();
            String requestBody = content.length > 0
                    ? new String(content, StandardCharsets.UTF_8)
                    : "";
            requestHash = idempotencyService.hashRequest(requestBody);
        } else {
            requestHash = (String) request.getAttribute("idempotency_request_hash");
        }

        // Execute the method
        Object result = joinPoint.proceed();

        // Store the response if it's a successful response
        if (result instanceof ResponseEntity<?> responseEntity) {

            if (responseEntity.getStatusCode().is2xxSuccessful()) {
                try {
                    String responseBody = objectMapper.writeValueAsString(responseEntity.getBody());
                    idempotencyService.storeIdempotencyKey(
                            idempotencyKey,
                            organizationId,
                            requestHash,
                            httpMethod,
                            requestPath,
                            responseEntity.getStatusCode().value(),
                            responseBody,
                            expiryHours != null ? expiryHours : 24
                    );
                    log.debug("Idempotency key stored for future requests: {}", idempotencyKey);
                } catch (Exception e) {
                    log.error("Error storing idempotency key", e);
                    // Don't fail the request if storing idempotency fails
                }
            }
        }

        return result;
    }

    private Idempotent getAnnotation(ProceedingJoinPoint joinPoint) {
        try {
            return joinPoint.getTarget().getClass()
                    .getMethod(joinPoint.getSignature().getName(),
                            ((org.aspectj.lang.reflect.MethodSignature) joinPoint.getSignature())
                                    .getParameterTypes())
                    .getAnnotation(Idempotent.class);
        } catch (Exception e) {
            return null;
        }
    }
}

