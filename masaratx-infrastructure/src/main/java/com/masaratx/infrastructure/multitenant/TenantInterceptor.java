package com.masaratx.infrastructure.multitenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@Slf4j
public class TenantInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String portalIdHeader = request.getHeader("X-Portal-Id");
        String organizationIdHeader = request.getHeader("X-Organization-Id");

        if (portalIdHeader != null && organizationIdHeader != null) {
            try {
                Long portalId = Long.parseLong(portalIdHeader);
                Long organizationId = Long.parseLong(organizationIdHeader);
                TenantContextHolder.setTenantContext(portalId, organizationId);
                log.debug("Tenant context set - Portal: {}, Organization: {}", portalId, organizationId);
            } catch (NumberFormatException e) {
                log.warn("Invalid tenant headers: portalId={}, organizationId={}", portalIdHeader, organizationIdHeader);
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContextHolder.clear();
    }
}

