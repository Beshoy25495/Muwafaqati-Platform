package com.masaratx.auth.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

@Slf4j
public class FeignEnvironmentPostProcessor implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        // Check if Eureka is enabled
        boolean eurekaEnabled = Boolean.parseBoolean(
            environment.getProperty("eureka.client.enabled", "false")
        );
        
        String userManagementServiceUrl = environment.getProperty(
            "user-management-service-url", 
            "http://localhost:8082"
        );
        
        Map<String, Object> properties = new HashMap<>();
        
        if (!eurekaEnabled) {
            // When Eureka is disabled, use direct URL
            properties.put("feign.user-management.url", userManagementServiceUrl);
            log.info("Eureka is disabled - Feign will use direct URL: {}", userManagementServiceUrl);
        } else {
            // When Eureka is enabled, use empty string to enable service discovery
            properties.put("feign.user-management.url", "");
            log.info("Eureka is enabled - Feign will use service discovery for masaratx-user-management");
        }
        
        // Add property source with high priority (but after system properties)
        environment.getPropertySources().addAfter(
            "systemProperties",
            new MapPropertySource("feignConfig", properties)
        );
    }
}

