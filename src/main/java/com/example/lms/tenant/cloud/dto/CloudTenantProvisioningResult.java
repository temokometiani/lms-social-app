package com.example.lms.tenant.cloud.dto;

public record CloudTenantProvisioningResult(
        String tenantId,
        String subdomain,
        String serviceInstanceId,
        String serviceBindingId,
        String instanceName,
        String bindingName
) {
}