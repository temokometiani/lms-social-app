package com.example.lms.tenant.cloud.service;

import com.example.lms.tenant.cloud.client.ServiceManagerClient;
import com.example.lms.tenant.cloud.config.properties.ServiceManagerProperties;
import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;
import com.example.lms.tenant.cloud.db.model.TenantProvisioningEntity;
import com.example.lms.tenant.cloud.db.routing.TenantDataSourceRegistry;
import com.example.lms.tenant.cloud.db.service.TenantDatabaseCredentialsResolver;
import com.example.lms.tenant.cloud.db.service.TenantLiquibaseService;
import com.example.lms.tenant.cloud.dto.CloudTenantProvisioningResult;
import com.example.lms.tenant.cloud.dto.ServiceManagerBindingResponse;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateBindingRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerCreateInstanceRequest;
import com.example.lms.tenant.cloud.dto.ServiceManagerResourceResponse;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Map;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class CloudTenantSchemaProvisioningService {

    private final ServiceManagerClient serviceManagerClient;
    private final ServiceManagerProperties serviceManagerProperties;
    private final CloudTenantResourceNameService resourceNameService;
    private final CloudTenantProvisioningPersistenceService persistenceService;
    private final TenantDatabaseCredentialsResolver tenantDatabaseCredentialsResolver;
    private final TenantLiquibaseService tenantLiquibaseService;
    private final TenantDataSourceRegistry tenantDataSourceRegistry;

    public CloudTenantProvisioningResult subscribe(String tenantId, String subdomain) {
        String instanceName = resourceNameService.buildInstanceName(tenantId);
        String bindingName = resourceNameService.buildBindingName(tenantId);

        ServiceManagerCreateInstanceRequest createInstanceRequest =
                new ServiceManagerCreateInstanceRequest(
                        instanceName,
                        serviceManagerProperties.hanaServicePlanId(),
                        serviceManagerProperties.spaceGuid(),
                        Map.of()
                );

        ServiceManagerResourceResponse instanceResponse =
                serviceManagerClient.createServiceInstance(createInstanceRequest);

        if (isNull(instanceResponse)) {
            throw new IllegalStateException(Text.FAILED_TO_CREATE_HANA_SERVICE_INSTANCE);
        }

        if (isNull(instanceResponse.id())) {
            throw new IllegalStateException(Text.FAILED_TO_CREATE_HANA_SERVICE_INSTANCE);
        }

        if (instanceResponse.id().isBlank()) {
            throw new IllegalStateException(Text.FAILED_TO_CREATE_HANA_SERVICE_INSTANCE);
        }

        ServiceManagerCreateBindingRequest createBindingRequest =
                new ServiceManagerCreateBindingRequest(
                        bindingName,
                        instanceResponse.id(),
                        Map.of()
                );

        ServiceManagerBindingResponse bindingResponse =
                serviceManagerClient.createServiceBinding(createBindingRequest);

        if (isNull(bindingResponse)) {
            throw new IllegalStateException(Text.FAILED_TO_CREATE_TENANT_HANA_SERVICE_BINDING);
        }

        if (isNull(bindingResponse.id())) {
            throw new IllegalStateException(Text.FAILED_TO_CREATE_TENANT_HANA_SERVICE_BINDING);
        }

        if (bindingResponse.id().isBlank()) {
            throw new IllegalStateException(Text.FAILED_TO_CREATE_TENANT_HANA_SERVICE_BINDING);
        }

        TenantDatabaseCredentials tenantDatabaseCredentials =
                tenantDatabaseCredentialsResolver.resolve(bindingResponse);

        tenantLiquibaseService.migrate(tenantDatabaseCredentials);

        persistenceService.save(
                TenantProvisioningEntity.builder()
                        .tenantId(tenantId)
                        .subdomain(subdomain)
                        .serviceInstanceId(instanceResponse.id())
                        .serviceBindingId(bindingResponse.id())
                        .instanceName(instanceName)
                        .bindingName(bindingName)
                        .schemaName(tenantDatabaseCredentials.schema())
                        .dbUrl(tenantDatabaseCredentials.url())
                        .dbUsername(tenantDatabaseCredentials.username())
                        .dbPassword(tenantDatabaseCredentials.password())
                        .driverClassName(tenantDatabaseCredentials.driverClassName())
                        .build()
        );

        return new CloudTenantProvisioningResult(
                tenantId,
                subdomain,
                instanceResponse.id(),
                bindingResponse.id(),
                instanceName,
                bindingName
        );
    }

    public void unsubscribe(String tenantId) {
        TenantProvisioningEntity tenant = persistenceService.findByTenantId(tenantId);

        serviceManagerClient.deleteServiceBinding(tenant.getServiceBindingId());
        serviceManagerClient.deleteServiceInstance(tenant.getServiceInstanceId());

        tenantDataSourceRegistry.evict(tenantId);

        persistenceService.delete(tenantId);
    }
}