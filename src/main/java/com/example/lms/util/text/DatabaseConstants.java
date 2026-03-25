package com.example.lms.util.text;

public final class DatabaseConstants {
    public static final String CREATE_SCHEMA_PREFIX = "CREATE SCHEMA IF NOT EXISTS ";
    public static final String DROP_SCHEMA_PREFIX = "DROP SCHEMA IF EXISTS ";
    public static final String CASCADE = " CASCADE";
    public static final String PREFIX = "tenant_";

    public static final String CURRENT_SCHEMA = "currentschema=";
    public static final String ENCRYPT = "encrypt=true";
    public static final String VALIDATE_CERTIFICATE = "validateCertificate=true";

    public static final String JDBC_URL_MUST_NOT_BE_EMPTY =
            "JDBC url must not be empty";
    public static final String SCHEMA_MUST_NOT_BE_EMPTY =
            "Schema must not be empty";

    public static final String USER = "user";
    public static final String PASSWORD = "password";
    public static final String SCHEMA = "schema";

    public static final String DB_URL = "db_url";
    public static final String DB_USERNAME = "db_username";
    public static final String DB_PASSWORD = "db_password";
    public static final String SCHEMA_NAME = "schema_name";
    public static final String DRIVER_CLASS_NAMING = "driver_class_name";

    public static final String DRIVER_CLASS_NAME = "com.sap.db.jdbc.Driver";

    public static final String TENANT_BINDING_CREDENTIALS_ARE_MISSING =
            "Tenant binding credentials are missing";
    public static final String MISSING_TENANT_DB_CREDENTIAL =
            "Missing tenant DB credential: ";
    public static final String TENANT_PROVISIONING_NOT_FOUND_FOR_TENANTID =
            "Tenant provisioning not found for tenantId: ";

    public static final int TENANT_MAXIMUM_POOL_SIZE = 5;
    public static final int TENANT_MINIMUM_IDLE = 0;
    public static final String TENANT_POOL_NAME_PREFIX = "tenant-pool-";

    public static final String UNKNOW_UNWRAP_TYPE = "Unknown unwrap type: ";

    private DatabaseConstants() {}
}