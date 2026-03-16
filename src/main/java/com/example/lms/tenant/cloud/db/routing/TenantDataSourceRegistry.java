package com.example.lms.tenant.cloud.db.routing;

import javax.sql.DataSource;

public interface TenantDataSourceRegistry {

    DataSource getProviderDataSource();

    DataSource getOrCreateTenantDataSource(String tenantId);

    void evict(String tenantId);
}