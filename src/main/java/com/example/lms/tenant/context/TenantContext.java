package com.example.lms.tenant.context;

import com.example.lms.tenant.model.TenantInfo;

public final class TenantContext {

    private static final ThreadLocal<TenantInfo> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(TenantInfo tenantInfo) {
        CURRENT_TENANT.set(tenantInfo);
    }

    public static TenantInfo get() {
        return CURRENT_TENANT.get();
    }

    public static String getTenantId() {
        TenantInfo tenantInfo = CURRENT_TENANT.get();
        return tenantInfo != null ? tenantInfo.tenantId() : null;
    }

    public static String getSubdomain() {
        TenantInfo tenantInfo = CURRENT_TENANT.get();
        return tenantInfo != null ? tenantInfo.subdomain() : null;
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}