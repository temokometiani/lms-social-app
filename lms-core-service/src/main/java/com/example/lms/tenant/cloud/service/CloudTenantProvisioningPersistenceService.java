package com.example.lms.tenant.cloud.service;

import com.example.lms.tenant.cloud.db.model.TenantProvisioningEntity;
import com.example.lms.tenant.cloud.db.repository.TenantProvisioningRepository;
import com.example.lms.util.text.*;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class CloudTenantProvisioningPersistenceService {

    private final TenantProvisioningRepository repository;

    public void save(TenantProvisioningEntity entity) {
        repository.save(entity);
    }

    public TenantProvisioningEntity findByTenantId(String tenantId) {
        return repository.findById(tenantId)
                .orElseThrow(() -> new IllegalStateException(
                        DatabaseConstants.TENANT_PROVISIONING_NOT_FOUND_FOR_TENANTID + tenantId
                ));
    }

    public Optional<TenantProvisioningEntity> findOptionalByTenantId(String tenantId) {
        return repository.findById(tenantId);
    }

    public void delete(String tenantId) {
        repository.deleteById(tenantId);
    }
}