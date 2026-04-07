package com.example.lms.tenant.cloud.db.routing;

import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;
import com.example.lms.tenant.cloud.db.service.TenantDataSourceFactory;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class TenantDataSourceRegistryImpl implements TenantDataSourceRegistry {

    @Qualifier("providerDataSource")
    private final DataSource providerDataSource;

    private final TenantProvisioningDataSourceDetailsService tenantProvisioningDataSourceDetailsService;
    private final TenantDataSourceFactory tenantDataSourceFactory;

    private final ConcurrentMap<String, DataSource> tenantDataSources = new ConcurrentHashMap<>();

    @Override
    public DataSource getProviderDataSource() {
        return providerDataSource;
    }

    @Override
    public DataSource getOrCreateTenantDataSource(String tenantId) {
        return tenantDataSources.computeIfAbsent(tenantId, this::createTenantDataSource);
    }

    @Override
    public void evict(String tenantId) {
        DataSource dataSource = tenantDataSources.remove(tenantId);

        if (dataSource instanceof HikariDataSource hikariDataSource) {
            hikariDataSource.close();
        }
    }

    private DataSource createTenantDataSource(String tenantId) {
        TenantDatabaseCredentials credentials =
                tenantProvisioningDataSourceDetailsService.getRequiredCredentials(tenantId);

        return tenantDataSourceFactory.create(credentials);
    }
}