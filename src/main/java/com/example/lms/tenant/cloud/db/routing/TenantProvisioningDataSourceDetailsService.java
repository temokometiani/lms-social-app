package com.example.lms.tenant.cloud.db.routing;

import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;

public interface TenantProvisioningDataSourceDetailsService {

    TenantDatabaseCredentials getRequiredCredentials(String tenantId);
}