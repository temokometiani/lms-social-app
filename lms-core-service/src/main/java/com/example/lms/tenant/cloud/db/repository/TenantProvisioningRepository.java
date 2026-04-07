package com.example.lms.tenant.cloud.db.repository;

import com.example.lms.tenant.cloud.db.model.TenantProvisioningEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TenantProvisioningRepository
        extends JpaRepository<TenantProvisioningEntity, String> {
}