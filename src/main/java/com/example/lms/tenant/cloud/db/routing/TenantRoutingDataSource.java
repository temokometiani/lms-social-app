package com.example.lms.tenant.cloud.db.routing;

import com.example.lms.tenant.cloud.db.hibernate.properties.MultiTenancyProperties;
import com.example.lms.tenant.context.TenantContext;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;

import javax.sql.DataSource;

import static java.util.Objects.isNull;

public class TenantRoutingDataSource extends AbstractRoutingDataSource {

    private final TenantDataSourceRegistry tenantDataSourceRegistry;
    private final MultiTenancyProperties multiTenancyProperties;

    public TenantRoutingDataSource(
            TenantDataSourceRegistry tenantDataSourceRegistry,
            MultiTenancyProperties multiTenancyProperties
    ) {
        this.tenantDataSourceRegistry = tenantDataSourceRegistry;
        this.multiTenancyProperties = multiTenancyProperties;
    }

    @Override
    protected Object determineCurrentLookupKey() {
        String tenantId = TenantContext.getTenantId();

        if (isNull(tenantId)) {
            return multiTenancyProperties.providerSchema();
        }

        if (tenantId.isBlank()) {
            return multiTenancyProperties.providerSchema();
        }

        return tenantId;
    }

    @Override
    protected DataSource determineTargetDataSource() {
        Object lookupKey = determineCurrentLookupKey();

        if (isNull(lookupKey)) {
            return tenantDataSourceRegistry.getProviderDataSource();
        }

        String tenantId = lookupKey.toString();

        if (tenantId.isBlank()) {
            return tenantDataSourceRegistry.getProviderDataSource();
        }

        if (tenantId.equals(multiTenancyProperties.providerSchema())) {
            return tenantDataSourceRegistry.getProviderDataSource();
        }

        return tenantDataSourceRegistry.getOrCreateTenantDataSource(tenantId);
    }
}