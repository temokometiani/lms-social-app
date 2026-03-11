package com.example.lms.tenant.cloud.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
public class CloudTenantResourceNameService {

    private static final String INSTANCE_PREFIX = "tenant-hana-";
    private static final String BINDING_PREFIX = "tenant-binding-";

    public String buildInstanceName(String tenantId) {
        return INSTANCE_PREFIX + normalize(tenantId);
    }

    public String buildBindingName(String tenantId) {
        return BINDING_PREFIX + normalize(tenantId);
    }

    private String normalize(String value) {
        return isNull(value)
                ? ""
                : value.trim()
                .toLowerCase()
                .replace("-", "_")
                .replaceAll("[^a-z0-9_]", "_");
    }
}