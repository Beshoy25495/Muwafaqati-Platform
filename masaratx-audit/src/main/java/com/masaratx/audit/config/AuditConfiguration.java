package com.masaratx.audit.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuration for audit service
 */
@Configuration
@EnableAsync
@RequiredArgsConstructor
public class AuditConfiguration {
    
    private final AuditProperties auditProperties;
    
    /**
     * Async executor for audit logging
     */
    @Bean(name = "auditTaskExecutor")
    @ConditionalOnProperty(name = "masaratx.audit.async-enabled", havingValue = "true", matchIfMissing = true)
    public Executor auditTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(auditProperties.getAsyncThreadPoolSize());
        executor.setMaxPoolSize(auditProperties.getAsyncThreadPoolSize() * 2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("audit-");
        executor.initialize();
        return executor;
    }
}

