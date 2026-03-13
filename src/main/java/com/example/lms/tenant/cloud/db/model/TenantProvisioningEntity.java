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
    @Column(name = "tenant_id", nullable = false, unique = true)
    private String tenantId;

    @Column(name = "subdomain", nullable = false)
    private String subdomain;

    @Column(name = "service_instance_id", nullable = false)
    private String serviceInstanceId;

    @Column(name = "service_binding_id", nullable = false)
    private String serviceBindingId;

    @Column(name = "instance_name", nullable = false)
    private String instanceName;

    @Column(name = "binding_name", nullable = false)
    private String bindingName;

    @Column(name = "schema_name", nullable = false)
    private String schemaName;
}