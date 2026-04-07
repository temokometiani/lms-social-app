package com.example.lms.tenant.cloud.db.service;

import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;
import com.example.lms.tenant.cloud.db.util.TenantJdbcUrlResolver;
import com.example.lms.util.text.*;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class TenantDataSourceFactory {

    private final TenantJdbcUrlResolver tenantJdbcUrlResolver;

    public DataSource create(TenantDatabaseCredentials credentials) {
        HikariDataSource dataSource = new HikariDataSource();

        dataSource.setDriverClassName(credentials.driverClassName());
        dataSource.setJdbcUrl(
                tenantJdbcUrlResolver.resolve(credentials.url(), credentials.schema())
        );
        dataSource.setUsername(credentials.username());
        dataSource.setPassword(credentials.password());
        dataSource.setMaximumPoolSize(DatabaseConstants.TENANT_MAXIMUM_POOL_SIZE);
        dataSource.setMinimumIdle(DatabaseConstants.TENANT_MINIMUM_IDLE);
        dataSource.setPoolName(DatabaseConstants.TENANT_POOL_NAME_PREFIX + credentials.schema());

        return dataSource;
    }
}