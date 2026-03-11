package com.example.lms.tenant.cloud.db.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tenant_provisioning")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TenantProvisioningEntity {

    @Id
    @Column(nullable = false, unique = true)
    private String tenantId;

    @Column(nullable = false)
    private String subdomain;

    @Column(nullable = false)
    private String serviceInstanceId;

    @Column(nullable = false)
    private String serviceBindingId;

    @Column(nullable = false)
    private String instanceName;

    @Column(nullable = false)
    private String bindingName;
}