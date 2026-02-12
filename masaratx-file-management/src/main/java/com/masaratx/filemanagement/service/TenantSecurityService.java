package com.masaratx.filemanagement.service;

import com.masaratx.common.exception.BusinessException;
import com.masaratx.infrastructure.multitenant.TenantAwarePrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Service to extract tenant and user information from Spring Security context
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TenantSecurityService {

    public Long getPortalId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof TenantAwarePrincipal principal) {
            return principal.getPortalId();
        }
        throw new BusinessException("Portal ID not found in security context", HttpStatus.UNAUTHORIZED);
    }

    public Long getOrganizationId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof TenantAwarePrincipal principal) {
            return principal.getOrganizationId();
        }
        throw new BusinessException("Organization ID not found in security context", HttpStatus.UNAUTHORIZED);
    }

    public Long getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof TenantAwarePrincipal principal) {
            return principal.getUserId();
        }
        throw new BusinessException("User ID not found in security context", HttpStatus.UNAUTHORIZED);
    }

    public TenantAwarePrincipal getPrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof TenantAwarePrincipal) {
            return (TenantAwarePrincipal) authentication.getPrincipal();
        }
        throw new BusinessException("Invalid security context", HttpStatus.UNAUTHORIZED);
    }
}

