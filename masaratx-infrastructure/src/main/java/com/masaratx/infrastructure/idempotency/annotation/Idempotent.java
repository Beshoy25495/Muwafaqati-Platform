package com.masaratx.infrastructure.idempotency.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to mark endpoints that should be idempotent.
 * 
 * Usage:
 * <pre>
 * {@code
 * @PostMapping
 * @Idempotent(expiryHours = 48)
 * public ResponseEntity<?> createResource(@RequestHeader("Idempotency-Key") String key, ...) {
 *     ...
 * }
 * }
 * </pre>
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface Idempotent {
    
    /**
     * Number of hours the idempotency key should be valid.
     * Default is 24 hours.
     */
    int expiryHours() default 24;
    
    /**
     * Whether to include request body in the hash calculation.
     * Default is true.
     */
    boolean includeBody() default true;
    
    /**
     * Custom header name for idempotency key.
     * Default is "Idempotency-Key".
     */
    String headerName() default "Idempotency-Key";
}

