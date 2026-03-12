package com.example.lms.tenant.cloud.db.dto;

public record TenantDatabaseCredentials(
        String url,
        String username,
        String password,
        String schema,
        String driverClassName
) {
}