package com.example.lms.tenant.cloud.dto;

public record CloudTenantProvisioningContext(
        String tenantId,
        String subdomain,
        String instanceName,
        String bindingName
) {
}