package com.example.lms.tenant.cloud.service;

import com.example.lms.tenant.cloud.db.model.TenantProvisioningEntity;
import com.example.lms.tenant.cloud.db.repository.TenantProvisioningRepository;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class CloudTenantProvisioningPersistenceService {

    private final TenantProvisioningRepository repository;

    public void save(TenantProvisioningEntity entity) {
        repository.save(entity);
    }

    public TenantProvisioningEntity findByTenantId(String tenantId) {
        return repository.findByTenantId(tenantId)
                .orElseThrow(() -> new IllegalStateException(Text.TENNANT_PROVISIONING_NOT_FOUND + tenantId));
    }

    public void delete(String tenantId) {
        repository.deleteById(tenantId);
    }
}