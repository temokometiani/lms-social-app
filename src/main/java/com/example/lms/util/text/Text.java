package com.example.lms.util.text;

public class Text {

    public static final String VCAP_SERVICES = "VCAP_SERVICES";
    public static final String URL = "url";
    public static final String HTTPS_SCHEME = "https://";
    public static final String SUBSCRIPTION_REQUESTBODY_MISSING = "Subscription request body is missing";
    public static final String MISSING_TENANT_SUBDOMAIN = "Missing tenant subdomain (subscribedSubdomain/subdomain)";
    public static final String SLASH = "/";
    public static final String DASH = "-";
    public static final String POINT = ".";
    public static final String EMPTY = "";
    public static final String AUTHORITIES = "authorities";
    public static final String OAUTH_TOKEN_PATH = "/oauth/token";
    public static final String CLAIM_ZID = "zid";
    public static final String CLAIM_SUBDOMAIN = "subdomain";
    public static final String TENANT_HEADER = "X-TENANT-ID";
    public static final String MISSING_TENANT_HEADER = "Missing X-TENANT-ID header";
    public static final String STATUS_CREATED = "CREATED";
    public static final String STATUS_DELETED = "DELETED";
    public static final String CREATE_SCHEMA_PREFIX = "CREATE SCHEMA IF NOT EXISTS ";
    public static final String DROP_SCHEMA_PREFIX = "DROP SCHEMA IF EXISTS ";
    public static final String CASCADE = " CASCADE";
    public static final String PREFIX = "tenant_";
    public static final String AUTHORIZATION = "Authorization";
    public static final String BEARER = "Bearer ";
    public static final String INSTANCES_PATH = "/v1/service_instances";
    public static final String BINDINGS_PATH = "/v1/service_bindings";
    public static final String TENANT_PROVISIONING_NOT_FOUND = "Tenant provisioning not found: ";
    public static final String INSTANCE_PREFIX = "tenant-hana-";
    public static final String BINDING_PREFIX = "tenant-binding-";
    public static final String FAILED_TO_CREATE_HANA_SERVICE_INSTANCE ="Failed to create tenant HANA service instance";
    public static final String FAILED_TO_CREATE_TENANT_HANA_SERVICE_BINDING ="Failed to create tenant HANA service binding";
    public static final String GRANT_TYPE = "grant_type";
    public static final String CLIENT_CREDENTIALS = "client_credentials";
    public static final String BASIC = "Basic ";
    public static final String FAILED_TO_OBTAIN_SERVICE_MANAGER_ACCESS_TOKEN="Failed to obtain Service Manager access token";
    public static final String TENANT_CHANGELOG = "db/changelog/db.changelog-tenant.yml";
    public static final String HANA_CONTEXT = "hana";
    public static final String FAILED_TO_RUN_LIQUIBASE_FOR_TENANT_SCHEMA = "Failed to run Liquibase for tenant schema: ";
    public static final int MAXIMUM_POOL_SIZE = 2;
    public static final int MINIMUM_IDLE = 0;
    public static final String POOL_NAME_PREFIX = "tenant-liquibase-";
    public static final String CURRENT_SCHEMA = "currentschema=";
    public static final String ENCRYPT = "encrypt=true";
    public static final String VALIDATE_CERTIFICATE = "validateCertificate=true";
    public static final String JDBC_URL_MUST_NOT_BE_EMPTY = "JDBC url must not be empty";
    public static final String SCEHAM_MUST_NOT_BE_EMPTY = "Schema must not be empty";
    public static final String USER = "user";
    public static final String PASSWORD = "password";
    public static final String SCHEMA = "schema";
    public static final String DRIVER_CLASS_NAME = "com.sap.db.jdbc.Driver";
    public static final String SERVICE_MANAGER_BINDING_RESPONSE_MUST_NOT_BE_NULL = "Service Manager binding response must not be null";
    public static final String TENANT_BINDING_CREDENTIALS_ARE_MISSING = "Tenant binding credentials are missing";
    public static final String MISSING_TENANT_DB_CREDENTIAL = "Missing tenant DB credential: ";
    public static final String DEFAULT_TENANT_SCHEMA = "USR_5KOF8KLMUL8BP2PKTUH9C10KY";
    public static final String TENANT_PROVISIONING_NOT_FOUND_FOR_TENANTID = "Tenant provisioning not found for tenantId: ";
    public static final int TENANT_MAXIMUM_POOL_SIZE = 5;
    public static final int TENANT_MINIMUM_IDLE = 0;
    public static final String TENANT_POOL_NAME_PREFIX = "tenant-pool-";
    private Text() {}

}
