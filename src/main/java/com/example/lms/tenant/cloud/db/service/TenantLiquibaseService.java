package com.example.lms.tenant.cloud.db.service;

import com.example.lms.tenant.cloud.db.dto.TenantDatabaseCredentials;
import com.example.lms.util.text.*;
import com.zaxxer.hikari.HikariDataSource;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.sql.Connection;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class TenantLiquibaseService {

    private final TenantDataSourceFactory tenantDataSourceFactory;

    public void migrate(TenantDatabaseCredentials credentials) {
        DataSource dataSource = tenantDataSourceFactory.create(credentials);

        try (Connection connection = dataSource.getConnection()) {
            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));

            database.setDefaultSchemaName(credentials.schema());
            database.setLiquibaseSchemaName(credentials.schema());

            Liquibase liquibase = new Liquibase(
                    LiquibaseConstants .TENANT_CHANGELOG,
                    new ClassLoaderResourceAccessor(),
                    database
            );

            liquibase.update(new Contexts(LiquibaseConstants .HANA_CONTEXT), new LabelExpression());

        } catch (Exception e) {
            throw new IllegalStateException(
                    LiquibaseConstants .FAILED_TO_RUN_LIQUIBASE_FOR_TENANT_SCHEMA + credentials.schema(),
                    e
            );
        } finally {
            if (dataSource instanceof HikariDataSource hikariDataSource) {
                hikariDataSource.close();
            }
        }
    }
}