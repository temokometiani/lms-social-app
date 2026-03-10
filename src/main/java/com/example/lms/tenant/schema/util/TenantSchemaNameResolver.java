package com.example.lms.tenant.schema.util;

import com.example.lms.util.text.Text;
import org.springframework.stereotype.Component;

@Component
public class TenantSchemaNameResolver {

    public String resolveSchemaName(String tenantId) {
        String normalizedTenantId = tenantId
                .trim()
                .toLowerCase()
                .replace("-", "_")
                .replaceAll("[^a-z0-9_]", "_");

        return Text.PREFIX + normalizedTenantId;
    }
}