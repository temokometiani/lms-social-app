package com.example.lms.tenant.cloud.db.config;

import com.example.lms.tenant.cloud.db.hibernate.properties.MultiTenancyProperties;
import com.example.lms.tenant.cloud.db.routing.TenantDataSourceRegistry;
import com.example.lms.tenant.cloud.db.routing.TenantRoutingDataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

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
        dataSource.setLenientFallback(true);
        dataSource.afterPropertiesSet();
        return dataSource;
    }
}