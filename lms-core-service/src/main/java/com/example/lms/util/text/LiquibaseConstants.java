package com.example.lms.util.text;

public final class LiquibaseConstants {
    public static final String TENANT_CHANGELOG = "db/changelog/db.changelog-tenant.yml";
    public static final String HANA_CONTEXT = "hana";
    public static final String FAILED_TO_RUN_LIQUIBASE_FOR_TENANT_SCHEMA =
            "Failed to run Liquibase for tenant schema: ";

    private LiquibaseConstants() {}
}