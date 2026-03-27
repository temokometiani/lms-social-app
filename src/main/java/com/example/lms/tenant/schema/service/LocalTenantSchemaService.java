package com.example.lms.tenant.schema.service;

import com.example.lms.tenant.schema.util.TenantSchemaNameResolver;
import com.example.lms.util.text.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@Profile("local")
@RequiredArgsConstructor
public class LocalTenantSchemaService {

    private final JdbcTemplate jdbcTemplate;
    private final TenantSchemaNameResolver schemaNameResolver;

    public String createSchema(String tenantId) {
        String schemaName = schemaNameResolver.resolveSchemaName(tenantId);

        jdbcTemplate.execute(DatabaseConstants.CREATE_SCHEMA_PREFIX + schemaName);

        return schemaName;
    }

    public String dropSchema(String tenantId) {
        String schemaName = schemaNameResolver.resolveSchemaName(tenantId);

        jdbcTemplate.execute(DatabaseConstants.DROP_SCHEMA_PREFIX + schemaName + DatabaseConstants.CASCADE);

        return schemaName;
    }
}