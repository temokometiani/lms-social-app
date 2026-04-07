package com.example.lms.tenant.cloud.db.hibernate.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.multitenancy")
public record MultiTenancyProperties(
        String providerSchema
) {
}