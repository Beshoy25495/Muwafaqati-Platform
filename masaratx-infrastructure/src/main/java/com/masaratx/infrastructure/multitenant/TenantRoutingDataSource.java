package com.masaratx.infrastructure.multitenant;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class TenantRoutingDataSource extends AbstractRoutingDataSource {

    private final Map<Object, Object> targetDataSources = new HashMap<>();
    private final DataSource defaultDataSource;

    public TenantRoutingDataSource(DataSource defaultDataSource) {
        this.defaultDataSource = defaultDataSource;
        setDefaultTargetDataSource(defaultDataSource);
    }

    @Override
    protected Object determineCurrentLookupKey() {
        String tenantId = TenantContextHolder.getTenantId();
        log.debug("Determining datasource for tenant: {}", tenantId);
        return tenantId != null ? tenantId : "default";
    }

    public void addDataSource(String tenantId, DataSource dataSource) {
        targetDataSources.put(tenantId, dataSource);
        setTargetDataSources(targetDataSources);
        afterPropertiesSet();
        log.info("Added datasource for tenant: {}", tenantId);
    }

    public void removeDataSource(String tenantId) {
        targetDataSources.remove(tenantId);
        setTargetDataSources(targetDataSources);
        afterPropertiesSet();
        log.info("Removed datasource for tenant: {}", tenantId);
    }
}

