package com.example.lms.tenant.local.service;

import com.example.lms.tenant.local.dto.LocalTenantProvisioningResponse;
import com.example.lms.tenant.schema.service.LocalTenantSchemaService;
import com.example.lms.util.text.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("local")
@RequiredArgsConstructor
public class LocalTenantProvisioningService {

    private final LocalTenantSchemaService localTenantSchemaService;

    public LocalTenantProvisioningResponse subscribe(String tenantId) {
        String schemaName = localTenantSchemaService.createSchema(tenantId);

        return new LocalTenantProvisioningResponse(
                tenantId,
                schemaName,
                DestinationConstants .STATUS_CREATED
        );
    }

    public LocalTenantProvisioningResponse unsubscribe(String tenantId) {
        String schemaName = localTenantSchemaService.dropSchema(tenantId);

        return new LocalTenantProvisioningResponse(
                tenantId,
                schemaName,
                DestinationConstants .STATUS_DELETED
        );
    }
}