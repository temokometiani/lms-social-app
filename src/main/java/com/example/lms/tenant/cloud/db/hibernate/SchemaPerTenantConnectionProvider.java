package com.example.lms.tenant.cloud.db.hibernate;

import com.example.lms.tenant.cloud.db.hibernate.properties.MultiTenancyProperties;
import com.example.lms.tenant.cloud.db.model.TenantProvisioningEntity;
import com.example.lms.tenant.cloud.service.CloudTenantProvisioningPersistenceService;
import lombok.RequiredArgsConstructor;
import org.hibernate.engine.jdbc.connections.spi.MultiTenantConnectionProvider;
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

    private final DataSource dataSource;
    private final MultiTenancyProperties multiTenancyProperties;
    private final CloudTenantProvisioningPersistenceService persistenceService;

    @Override
    public Connection getAnyConnection() throws SQLException {
        return dataSource.getConnection();
    }

    @Override
    public void releaseAnyConnection(Connection connection) throws SQLException {
        connection.close();
    }

    @Override
    public Connection getConnection(String tenantIdentifier) throws SQLException {
        Connection connection = getAnyConnection();
        connection.setSchema(resolveSchemaName(tenantIdentifier));
        return connection;
    }

    @Override
    public void releaseConnection(String tenantIdentifier, Connection connection) throws SQLException {
        try {
            connection.setSchema(multiTenancyProperties.providerSchema());
        } finally {
            connection.close();
        }
    }

    @Override
    public boolean supportsAggressiveRelease() {
        return false;
    }

    @Override
    public boolean isUnwrappableAs(Class unwrapType) {
        return MultiTenantConnectionProvider.class.equals(unwrapType)
                || SchemaPerTenantConnectionProvider.class.isAssignableFrom(unwrapType);
    }

    @Override
    public <T> T unwrap(Class<T> unwrapType) {
        if (isUnwrappableAs(unwrapType)) {
            return unwrapType.cast(this);
        }
        throw new IllegalArgumentException("Unknown unwrap type: " + unwrapType);
    }

    private String resolveSchemaName(String tenantIdentifier) {
        if (isNull(tenantIdentifier) || tenantIdentifier.isBlank()) {
            return multiTenancyProperties.providerSchema();
        }

        if (tenantIdentifier.equals(multiTenancyProperties.providerSchema())) {
            return multiTenancyProperties.providerSchema();
        }

        TenantProvisioningEntity tenant = persistenceService.findByTenantId(tenantIdentifier);
        return tenant.getSchemaName();
    }
}