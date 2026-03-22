package com.example.lms.tenant.cloud.db.routing;

import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;
import com.example.lms.util.text.Text;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class TenantProvisioningDataSourceDetailsServiceImpl
        implements TenantProvisioningDataSourceDetailsService {


    @Qualifier("providerJdbcTemplate")
    private final JdbcTemplate providerJdbcTemplate;

    @Override
    public TenantDatabaseCredentials getRequiredCredentials(String tenantId) {
        return providerJdbcTemplate.query(
                """
                select db_url, db_username, db_password, schema_name, driver_class_name
                from tenant_provisioning
                where tenant_id = ?
                """,
                resultSet -> {
                    if (!resultSet.next()) {
                        throw new IllegalStateException(
                                Text.TENANT_PROVISIONING_NOT_FOUND_FOR_TENANTID + tenantId
                        );
                    }

                    return new TenantDatabaseCredentials(
                            resultSet.getString(Text.DB_URL),
                            resultSet.getString(Text.DB_USERNAME),
                            resultSet.getString(Text.DB_PASSWORD),
                            resultSet.getString(Text.SCHEMA_NAME),
                            resultSet.getString(Text.DRIVER_CLASS_NAMING)
                    );
                },
                tenantId
        );
    }
}