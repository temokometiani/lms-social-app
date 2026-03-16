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

    @Column(name = "db_url", nullable = false, length = 2000)
    private String dbUrl;

    @Column(name = "db_username", nullable = false)
    private String dbUsername;

    @Column(name = "db_password", nullable = false)
    private String dbPassword;

    @Column(name = "driver_class_name", nullable = false)
    private String driverClassName;
}