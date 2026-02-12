package com.masaratx.auth.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Slf4j
@Configuration
public class FeignConfig {

    // URL configuration is handled by FeignEnvironmentPostProcessor
    // which runs early in the Spring Boot lifecycle to conditionally set
    // feign.user-management.url based on Eureka enabled status

    /**
     * Configure Feign client based on Eureka enabled status
     * - If Eureka is disabled: use direct HTTP client (bypasses service discovery)
     * - If Eureka is enabled: use default load balancer client (uses service discovery)
     */
    @Bean
    @Primary
    @ConditionalOnProperty(name = "eureka.client.enabled", havingValue = "false", matchIfMissing = true)
    public feign.Client feignClientDirect() {
        log.info("Eureka is disabled - configuring Feign to use direct HTTP client");
        // When Eureka is disabled, use simple HTTP client (direct URLs)
        return new feign.Client.Default(null, null);
    }

    // When Eureka is enabled, Spring Cloud will automatically configure
    // FeignBlockingLoadBalancerClient, so we don't need a separate bean
}
