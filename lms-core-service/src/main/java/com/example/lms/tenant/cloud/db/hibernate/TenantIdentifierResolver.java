package com.example.lms.tenant.cloud.db.hibernate;

import com.example.lms.tenant.cloud.db.hibernate.properties.MultiTenancyProperties;
import com.example.lms.tenant.context.TenantContext;
import org.hibernate.context.spi.CurrentTenantIdentifierResolver;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import static java.util.Objects.isNull;

@Component
@Profile("cloud")
public class TenantIdentifierResolver implements CurrentTenantIdentifierResolver {

    private final MultiTenancyProperties multiTenancyProperties;

    public TenantIdentifierResolver(MultiTenancyProperties multiTenancyProperties) {
        this.multiTenancyProperties = multiTenancyProperties;
    }

    @Override
    public String resolveCurrentTenantIdentifier() {
        String tenantId = TenantContext.getTenantId();

        if (isNull(tenantId) || tenantId.isBlank()) {
            return multiTenancyProperties.providerSchema();
        }

        return tenantId;
    }

    @Override
    public boolean validateExistingCurrentSessions() {
        return true;
    }
}