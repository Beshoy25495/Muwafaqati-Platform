package com.masaratx.infrastructure.multitenant;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Principal interface that includes tenant information
 */
public interface TenantAwarePrincipal extends UserDetails {
    Long getPortalId();
    Long getOrganizationId();
    Long getUserId();
}

