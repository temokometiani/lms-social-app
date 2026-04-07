package com.example.lms.tenant.cloud.db.hibernate;

import com.example.lms.tenant.cloud.db.hibernate.properties.MultiTenancyProperties;
import com.example.lms.util.text.*;
import lombok.RequiredArgsConstructor;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;

import static java.util.Objects.isNull;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class SchemaPerTenantConnectionProvider implements MultiTenantConnectionProvider {

    @Qualifier("providerDataSource")
    private final DataSource providerDataSource;

    @Qualifier("tenantRoutingDataSource")
    private final DataSource tenantRoutingDataSource;

    private final MultiTenancyProperties multiTenancyProperties;

    @Override
    public Connection getAnyConnection() throws SQLException {
        return providerDataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        if (isNull(tenantIdentifier)) {
            return providerDataSource.getConnection();
        }

        if (tenantIdentifier.isBlank()) {
            return providerDataSource.getConnection();
        }

        if (tenantIdentifier.equals(multiTenancyProperties.providerSchema())) {
            return providerDataSource.getConnection();
        }

        return tenantRoutingDataSource.getConnection();
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class unwrapType) {
        if (MultiTenantConnectionProvider.class.equals(unwrapType)) {
            return true;
        }

        return SchemaPerTenantConnectionProvider.class.isAssignableFrom(unwrapType);
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        if (isUnwrappableAs(unwrapType)) {
            return unwrapType.cast(this);
        }

        throw new IllegalArgumentException(DatabaseConstants.UNKNOW_UNWRAP_TYPE + unwrapType);
    }
}