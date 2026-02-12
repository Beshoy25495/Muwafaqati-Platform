package com.masaratx.infrastructure.idempotency.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.infrastructure.idempotency.entity.IdempotencyKey;
import com.masaratx.infrastructure.idempotency.repository.IdempotencyKeyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;

/**
 * Service for managing idempotency keys.
 * Ensures that duplicate requests with the same idempotency key return the same response.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotencyService {

    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private static final int DEFAULT_EXPIRY_HOURS = 24;

    /**
     * Check if an idempotency key exists and is valid.
     * Returns the cached response if found, null otherwise.
     */
    @Transactional(readOnly = true)
    public Optional<IdempotencyResponse> checkIdempotency(String idempotencyKey, Long organizationId, 
                                                          String requestHash, String httpMethod, String requestPath) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return Optional.empty();
        }

        Optional<IdempotencyKey> existing = idempotencyKeyRepository.findByKeyAndOrganization(
                idempotencyKey, organizationId);

        if (existing.isEmpty()) {
            return Optional.empty();
        }

        IdempotencyKey key = existing.get();

        // Check if expired
        if (!key.isValid()) {
            log.warn("Idempotency key expired: {}", idempotencyKey);
            return Optional.empty();
        }

        // Check if request matches (same hash)
        if (!key.matchesRequest(requestHash)) {
            throw new BusinessException(
                    "Idempotency key already used with different request", 
                    HttpStatus.CONFLICT);
        }

        // Update last used timestamp
        key.setLastUsedAt(LocalDateTime.now());
        idempotencyKeyRepository.save(key);

        log.info("Idempotency key found, returning cached response: {}", idempotencyKey);
        return Optional.of(IdempotencyResponse.builder()
                .status(key.getResponseStatus())
                .body(key.getResponseBody())
                .build());
    }

    /**
     * Store the idempotency key and response for future requests.
     */
    @Transactional
    public void storeIdempotencyKey(String idempotencyKey, Long organizationId, String requestHash,
                                    String httpMethod, String requestPath, Integer responseStatus,
                                    String responseBody, Integer expiryHours) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return;
        }

        int hours = expiryHours != null ? expiryHours : DEFAULT_EXPIRY_HOURS;
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(hours);

        IdempotencyKey key = IdempotencyKey.builder()
                .idempotencyKey(idempotencyKey)
                .organizationId(organizationId)
                .requestHash(requestHash)
                .httpMethod(httpMethod)
                .requestPath(requestPath)
                .responseStatus(responseStatus)
                .responseBody(responseBody)
                .expiresAt(expiresAt)
                .build();

        idempotencyKeyRepository.save(key);
        log.debug("Idempotency key stored: {}", idempotencyKey);
    }

    /**
     * Generate SHA-256 hash of the request body.
     */
    public String hashRequest(String requestBody) {
        if (requestBody == null || requestBody.isBlank()) {
            return "";
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(requestBody.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            log.error("Error generating request hash", e);
            throw new BusinessException("Error processing request", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Clean up expired idempotency keys.
     */
    @Transactional
    public void cleanupExpiredKeys() {
        idempotencyKeyRepository.deleteExpiredKeys(LocalDateTime.now());
        log.info("Expired idempotency keys cleaned up");
    }

    /**
     * Response wrapper for idempotency check.
     */
    @lombok.Data
    @lombok.Builder
    public static class IdempotencyResponse {
        private Integer status;
        private String body;
    }
}

