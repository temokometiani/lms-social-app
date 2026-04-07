package com.example.lms.tenant.context;

import com.example.lms.tenant.model.TenantInfo;

import static java.util.Objects.isNull;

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
        TenantInfo tenant = CURRENT_TENANT.get();
        return isNull(tenant) ? null : tenant.tenantId();
    }

    public static String getSubdomain() {
        TenantInfo tenant = CURRENT_TENANT.get();
        return isNull(tenant) ? null : tenant.subdomain();
    }

    public static void clear() {
        CURRENT_TENANT.remove();
    }
}