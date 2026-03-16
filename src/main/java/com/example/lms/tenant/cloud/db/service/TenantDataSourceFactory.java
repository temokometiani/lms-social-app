package com.example.lms.tenant.cloud.db.service;

import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;
import com.example.lms.tenant.cloud.db.util.TenantJdbcUrlResolver;
import com.example.lms.util.text.Text;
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
        dataSource.setMaximumPoolSize(Text.TENANT_MAXIMUM_POOL_SIZE);
        dataSource.setMinimumIdle(Text.TENANT_MINIMUM_IDLE);
        dataSource.setPoolName(Text.TENANT_POOL_NAME_PREFIX + credentials.schema());

        return dataSource;
    }
}