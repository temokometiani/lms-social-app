package com.example.lms.tenant.cloud.db.config;

import com.example.lms.tenant.cloud.db.hibernate.properties.MultiTenancyProperties;
import com.example.lms.tenant.cloud.db.routing.TenantDataSourceRegistry;
import com.example.lms.tenant.cloud.db.routing.TenantRoutingDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

@Configuration
@Profile("cloud")
public class RoutingDataSourceConfig {

    @Bean(name = "tenantRoutingDataSource")
    public TenantRoutingDataSource tenantRoutingDataSource(
            TenantDataSourceRegistry tenantDataSourceRegistry,
            MultiTenancyProperties multiTenancyProperties
    ) {
        TenantRoutingDataSource dataSource = new TenantRoutingDataSource(
                tenantDataSourceRegistry,
                multiTenancyProperties
        );

        DataSource providerDataSource = tenantDataSourceRegistry.getProviderDataSource();

        Map<Object, Object> targetDataSources = new HashMap<>();
        targetDataSources.put(multiTenancyProperties.providerSchema(), providerDataSource);

        dataSource.setDefaultTargetDataSource(providerDataSource);
        dataSource.setTargetDataSources(targetDataSources);
        dataSource.setLenientFallback(true);
        dataSource.afterPropertiesSet();

        return dataSource;
    }
}