package com.example.lms.tenant.cloud.service;

import com.example.lms.util.text.Text;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
public class CloudTenantResourceNameService {

    public String buildInstanceName(String tenantId) {
        return Text.INSTANCE_PREFIX + normalize(tenantId);
    }

    public String buildBindingName(String tenantId) {
        return Text.BINDING_PREFIX + normalize(tenantId);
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