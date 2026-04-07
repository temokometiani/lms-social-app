package com.example.lms.tenant.model;

public record TenantInfo(String tenantId, String subdomain) {
    public TenantInfo(String tenantId) {
        this(tenantId, null);
    }
}