package com.masaratx.infrastructure.multitenant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.task.TaskDecorator;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Task decorator to propagate tenant context and security context to async operations
 */
@Slf4j
public class AsyncTenantContextTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(Runnable runnable) {
        // Capture current tenant context
        TenantContextHolder.TenantContext tenantContext = TenantContextHolder.getTenantContext();
        Long portalId = TenantContextHolder.getPortalId();
        Long organizationId = TenantContextHolder.getOrganizationId();
        
        // Capture security context
        SecurityContext securityContext = SecurityContextHolder.getContext();
        Authentication authentication = securityContext.getAuthentication();

        return () -> {
            try {
                // Set tenant context in the new thread
                if (tenantContext != null) {
                    TenantContextHolder.setTenantContext(tenantContext.getPortalId(), tenantContext.getOrganizationId());
                } else if (portalId != null && organizationId != null) {
                    TenantContextHolder.setTenantContext(portalId, organizationId);
                }

                // Set security context in the new thread
                if (authentication != null) {
                    SecurityContextHolder.setContext(securityContext);
                }

                log.debug("Tenant and security context propagated to async thread - Portal: {}, Organization: {}", 
                        portalId, organizationId);

                // Execute the actual task
                runnable.run();
            } finally {
                // Clean up context after execution
                TenantContextHolder.clear();
                SecurityContextHolder.clearContext();
            }
        };
    }
}

