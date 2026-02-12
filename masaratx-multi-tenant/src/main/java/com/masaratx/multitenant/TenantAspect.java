package com.masaratx.multitenant;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@Aspect
@Component
public class TenantAspect {

    @Around("@annotation(com.masaratx.multitenant.TenantRequired)")
    public Object setTenantContext(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String tenantIdHeader = request.getHeader("X-Company-Id");
                
                if (tenantIdHeader != null) {
                    Long tenantId = Long.parseLong(tenantIdHeader);
                    TenantContext.setTenantId(tenantId);
                    log.debug("Tenant context set to: {}", tenantId);
                }
            }
            
            return joinPoint.proceed();
        } finally {
            TenantContext.clear();
        }
    }
}

