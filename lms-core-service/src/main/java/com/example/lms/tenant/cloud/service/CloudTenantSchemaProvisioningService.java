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
import com.example.lms.util.text.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Map;

import static java.util.Objects.isNull;

@Slf4j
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
        log.info("Cloud tenant provisioning started: tenantId={}, subdomain={}", tenantId, subdomain);

        TenantProvisioningEntity existingTenant = persistenceService.findOptionalByTenantId(tenantId)
                .orElse(null);

        if (!isNull(existingTenant)) {
            log.warn(
                    "Tenant already provisioned, returning existing resources: tenantId={}, instanceId={}, bindingId={}",
                    tenantId,
                    existingTenant.getServiceInstanceId(),
                    existingTenant.getServiceBindingId()
            );

            return new CloudTenantProvisioningResult(
                    existingTenant.getTenantId(),
                    existingTenant.getSubdomain(),
                    existingTenant.getServiceInstanceId(),
                    existingTenant.getServiceBindingId(),
                    existingTenant.getInstanceName(),
                    existingTenant.getBindingName()
            );
        }

        String instanceName = resourceNameService.buildInstanceName(tenantId);
        String bindingName = resourceNameService.buildBindingName(tenantId);

        String instanceId = null;
        String bindingId = null;

        try {
            log.info(
                    "Creating Service Manager instance and binding: tenantId={}, instanceName={}, bindingName={}",
                    tenantId,
                    instanceName,
                    bindingName
            );

            ServiceManagerCreateInstanceRequest createInstanceRequest =
                    new ServiceManagerCreateInstanceRequest(
                            tenantId,
                            instanceName,
                            serviceManagerProperties.hanaServicePlanId(),
                            serviceManagerProperties.spaceGuid(),
                            Map.of()
                    );

            ServiceManagerResourceResponse instanceResponse =
                    serviceManagerClient.createServiceInstance(createInstanceRequest);

            if (isNull(instanceResponse) || isNull(instanceResponse.id()) || instanceResponse.id().isBlank()) {
                throw new IllegalStateException(ServiceManagerConstants.FAILED_TO_CREATE_HANA_SERVICE_INSTANCE);
            }

            instanceId = instanceResponse.id();

            log.info("Service instance created: tenantId={}, instanceId={}", tenantId, instanceId);

            ServiceManagerCreateBindingRequest createBindingRequest =
                    new ServiceManagerCreateBindingRequest(
                            bindingName,
                            instanceId,
                            Map.of()
                    );

            ServiceManagerBindingResponse bindingResponse =
                    serviceManagerClient.createServiceBinding(createBindingRequest);

            if (isNull(bindingResponse) || isNull(bindingResponse.id()) || bindingResponse.id().isBlank()) {
                throw new IllegalStateException(ServiceManagerConstants.FAILED_TO_CREATE_TENANT_HANA_SERVICE_BINDING);
            }

            bindingId = bindingResponse.id();

            log.info("Service binding created: tenantId={}, bindingId={}", tenantId, bindingId);

            TenantDatabaseCredentials tenantDatabaseCredentials =
                    tenantDatabaseCredentialsResolver.resolve(bindingResponse);

            log.info(
                    "Tenant database credentials resolved: tenantId={}, schema={}",
                    tenantId,
                    tenantDatabaseCredentials.schema()
            );

            tenantLiquibaseService.migrate(tenantDatabaseCredentials);

            log.info(
                    "Tenant Liquibase migration finished: tenantId={}, schema={}",
                    tenantId,
                    tenantDatabaseCredentials.schema()
            );

            TenantProvisioningEntity entity = TenantProvisioningEntity.builder()
                    .tenantId(tenantId)
                    .subdomain(subdomain)
                    .serviceInstanceId(instanceId)
                    .serviceBindingId(bindingId)
                    .instanceName(instanceName)
                    .bindingName(bindingName)
                    .schemaName(tenantDatabaseCredentials.schema())
                    .dbUrl(tenantDatabaseCredentials.url())
                    .dbUsername(tenantDatabaseCredentials.username())
                    .dbPassword(tenantDatabaseCredentials.password())
                    .driverClassName(tenantDatabaseCredentials.driverClassName())
                    .build();

            persistenceService.save(entity);

            log.info(
                    "Tenant provisioning metadata saved: tenantId={}, schema={}, instanceId={}, bindingId={}",
                    tenantId,
                    tenantDatabaseCredentials.schema(),
                    instanceId,
                    bindingId
            );

            log.info("Cloud tenant provisioning finished: tenantId={}", tenantId);

            return new CloudTenantProvisioningResult(
                    tenantId,
                    subdomain,
                    instanceId,
                    bindingId,
                    instanceName,
                    bindingName
            );

        } catch (Exception ex) {
            log.error("Cloud tenant provisioning failed, starting rollback: tenantId={}", tenantId, ex);

            try {
                tenantDataSourceRegistry.evict(tenantId);
                log.info("Rollback datasource eviction finished: tenantId={}", tenantId);
            } catch (Exception cleanupEx) {
                log.error("Rollback datasource eviction failed: tenantId={}", tenantId, cleanupEx);
            }

            if (!isNull(bindingId) && !bindingId.isBlank()) {
                try {
                    serviceManagerClient.deleteServiceBinding(bindingId);
                    log.info("Rollback binding delete finished: tenantId={}, bindingId={}", tenantId, bindingId);
                } catch (Exception cleanupEx) {
                    log.error("Rollback binding delete failed: tenantId={}, bindingId={}", tenantId, bindingId, cleanupEx);
                }
            }

            if (!isNull(instanceId) && !instanceId.isBlank()) {
                try {
                    deleteServiceInstanceWithRetry(tenantId, instanceId);
                } catch (Exception cleanupEx) {
                    log.error("Rollback instance delete failed: tenantId={}, instanceId={}", tenantId, instanceId, cleanupEx);
                }
            }

            throw ex;
        }
    }

    public void unsubscribe(String tenantId) {
        log.info("Cloud tenant cleanup started: tenantId={}", tenantId);

        TenantProvisioningEntity tenant = persistenceService.findOptionalByTenantId(tenantId)
                .orElse(null);

        if (isNull(tenant)) {
            log.warn("Tenant not found or already removed: tenantId={}", tenantId);
            return;
        }

        try {
            serviceManagerClient.deleteServiceBinding(tenant.getServiceBindingId());
            log.info("Service binding delete finished: tenantId={}, bindingId={}", tenantId, tenant.getServiceBindingId());
        } catch (Exception ex) {
            log.error("Service binding delete failed: tenantId={}, bindingId={}", tenantId, tenant.getServiceBindingId(), ex);
        }

        try {
            deleteServiceInstanceWithRetry(tenantId, tenant.getServiceInstanceId());
        } catch (Exception ex) {
            log.error("Service instance delete failed: tenantId={}, instanceId={}", tenantId, tenant.getServiceInstanceId(), ex);
        }

        try {
            tenantDataSourceRegistry.evict(tenantId);
            log.info("Tenant datasource evicted: tenantId={}", tenantId);
        } catch (Exception ex) {
            log.error("Tenant datasource eviction failed: tenantId={}", tenantId, ex);
        }

        try {
            persistenceService.delete(tenantId);
            log.info("Tenant provisioning metadata deleted: tenantId={}", tenantId);
        } catch (Exception ex) {
            log.error("Tenant provisioning metadata delete failed: tenantId={}", tenantId, ex);
        }

        log.info("Cloud tenant cleanup finished: tenantId={}", tenantId);
    }

    private void deleteServiceInstanceWithRetry(String tenantId, String instanceId) {
        int maxAttempts = 5;
        long sleepMs = 3000;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            try {
                serviceManagerClient.deleteServiceInstance(instanceId);
                log.info("Service instance delete finished: tenantId={}, instanceId={}", tenantId, instanceId);
                return;
            } catch (Exception ex) {
                if (attempt == maxAttempts) {
                    throw ex;
                }

                log.warn(
                        "Service instance delete not ready yet, retrying: tenantId={}, instanceId={}, attempt={}/{}",
                        tenantId,
                        instanceId,
                        attempt,
                        maxAttempts
                );

                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(
                            ServiceManagerConstants.INTERRUPTED_WHILE_RETRYING_SERVICE_MANAGER_INSTANCE_DELETE + instanceId,
                            interruptedException
                    );
                }
            }
        }
    }
}