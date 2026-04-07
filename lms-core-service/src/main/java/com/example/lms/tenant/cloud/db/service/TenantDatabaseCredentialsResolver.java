package com.example.lms.tenant.cloud.db.service;

import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;
import com.example.lms.tenant.cloud.dto.ServiceManagerBindingResponse;
import com.example.lms.util.text.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Map;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
public class TenantDatabaseCredentialsResolver {

    public TenantDatabaseCredentials resolve(ServiceManagerBindingResponse bindingResponse) {
        if (isNull(bindingResponse)) {
            throw new IllegalArgumentException(ServiceManagerConstants.SERVICE_MANAGER_BINDING_RESPONSE_MUST_NOT_BE_NULL);
        }

        Map<String, Object> credentials = bindingResponse.credentials();
        if (isNull(credentials) || credentials.isEmpty()) {
            throw new IllegalStateException(DatabaseConstants.TENANT_BINDING_CREDENTIALS_ARE_MISSING);
        }

        return new TenantDatabaseCredentials(
                getRequired(credentials, CommonConstants.URL),
                getRequired(credentials, DatabaseConstants.USER),
                getRequired(credentials, DatabaseConstants.PASSWORD),
                getRequired(credentials, DatabaseConstants.SCHEMA),
                DatabaseConstants.DRIVER_CLASS_NAME
        );
    }

    private String getRequired(Map<String, Object> credentials, String key) {
        Object value = credentials.get(key);

        if (isNull(value) || value.toString().isBlank()) {
            throw new IllegalStateException(DatabaseConstants.MISSING_TENANT_DB_CREDENTIAL + key);
        }

        return value.toString();
    }
}