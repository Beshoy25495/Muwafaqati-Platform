package com.masaratx.infrastructure.multitenant;

import com.masaratx.common.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

/**
 * Validates tenant information from request headers against JWT token claims
 * Ensures users can only access resources from their own organization/portal
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TenantValidationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            // Allow unauthenticated requests (will be handled by security filter)
            return true;
        }

        // Extract tenant from JWT token claims (stored in authentication details)
        TenantInfo tokenTenant = extractTenantFromAuthentication(authentication);
        
        if (tokenTenant == null) {
            log.warn("No tenant information found in authentication token");
            throw new BusinessException("Invalid authentication token - missing tenant information", HttpStatus.UNAUTHORIZED);
        }

        // Set tenant context for the request from token claims (not from headers)
        TenantContextHolder.setTenantContext(tokenTenant.getPortalId(), tokenTenant.getOrganizationId());
        log.debug("Tenant context set from token claims - Portal: {}, Organization: {}", 
                tokenTenant.getPortalId(), tokenTenant.getOrganizationId());

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContextHolder.clear();
    }

    private TenantInfo extractTenantFromAuthentication(Authentication authentication) {
        // Try to get from authentication details (custom implementation)
        if (authentication.getDetails() instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> details = (Map<String, Object>) authentication.getDetails();
            Object portalId = details.get("portalId");
            Object organizationId = details.get("organizationId");
            
            if (portalId != null && organizationId != null) {
                return new TenantInfo(
                    Long.parseLong(portalId.toString()),
                    Long.parseLong(organizationId.toString())
                );
            }
        }

        // Try to get from principal (if it's a custom principal)
        if (authentication.getPrincipal() instanceof TenantAwarePrincipal) {
            TenantAwarePrincipal principal = (TenantAwarePrincipal) authentication.getPrincipal();
            return new TenantInfo(principal.getPortalId(), principal.getOrganizationId());
        }

        return null;
    }

    @lombok.Value
    private static class TenantInfo {
        Long portalId;
        Long organizationId;
    }
}

