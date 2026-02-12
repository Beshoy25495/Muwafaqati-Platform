package com.masaratx.infrastructure.multitenant;

import lombok.Getter;
import lombok.Setter;

public class TenantContextHolder {
    private static final ThreadLocal<TenantContext> TENANT_CONTEXT = new ThreadLocal<>();

    public static void setTenantContext(Long portalId, Long organizationId) {
        TenantContext context = new TenantContext();
        context.setPortalId(portalId);
        context.setOrganizationId(organizationId);
        TENANT_CONTEXT.set(context);
    }

    public static TenantContext getTenantContext() {
        return TENANT_CONTEXT.get();
    }

    public static Long getPortalId() {
        TenantContext context = TENANT_CONTEXT.get();
        return context != null ? context.getPortalId() : null;
    }

    public static Long getOrganizationId() {
        TenantContext context = TENANT_CONTEXT.get();
        return context != null ? context.getOrganizationId() : null;
    }

    public static String getTenantId() {
        TenantContext context = TENANT_CONTEXT.get();
        if (context != null && context.getPortalId() != null && context.getOrganizationId() != null) {
            return context.getPortalId() + "_" + context.getOrganizationId();
        }
        return null;
    }

    public static void clear() {
        TENANT_CONTEXT.remove();
    }

    @Getter
    @Setter
    public static class TenantContext {
        private Long portalId;
        private Long organizationId;
    }
}

