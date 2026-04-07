package com.example.lms.tenant.local.dto;

public record LocalTenantProvisioningResponse(
        String tenantId,
        String schemaName,
        String status
) {
}