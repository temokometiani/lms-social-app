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
    public static final String INSTANCES_PATH = "/v1/service_instances";
    public static final String BINDINGS_PATH = "/v1/service_bindings";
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
    public static final String TENANT_PROVISIONING_NOT_FOUND_FOR_TENANTID = "Tenant provisioning not found for tenantId: ";
    public static final int TENANT_MAXIMUM_POOL_SIZE = 5;
    public static final int TENANT_MINIMUM_IDLE = 0;
    public static final String TENANT_POOL_NAME_PREFIX = "tenant-pool-";
    public static final String AUTH_IS_MISSING_IN_SECURITY_CONTEXT = "Authentication is missing in security context" ;
    public static final String AUTH_PRINCIPAL_IS_NOT_A_JWT = "Authenticated principal is not a Jwt";
    public static final String JWT_TOKEN_VALUE_IS_MISSING = "JWT token value is missing" ;
    public static final String JWT_TOKEN_VALUE_IS_BLANK = "JWT token value is blank" ;
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String DESTINATION_CONFIGURATION_SEGMENT = "destination-configuration";
    public static final String API_VERSION_V1_SEGMENT = "v1";
    public static final String DESTINATION_NOT_FOUND = "Destination not found: ";
    public static final String TOKEN_PATH = "/oauth/token";
    public static final String XSUAA_TOKEN_RESPONSE_IS_NULL = "XSUAA token response is null";
    public static final String XSUAA_TOKEN_RESPOSE_HAS_NO_ACCESS_TOKEN = "XSUAA token response has no access_token";
    public static final String XSUAA_TOKEN_RESPONSE_HAS_BLANK_ACCESS_TOKEN = "XSUAA token response has blank access_token";
    public static final String MAIL_HOST = "mail.host";
    public static final String MAIL_PORT = "mail.port";
    public static final String MAIL_USERNAME = "mail.username";
    public static final String MAIL_PASSWORD = "mail.password";
    public static final String MAIL_FROM = "mail.from";
    public static final String MAIL_SMTP_STARTTLS_ENABLED = "mail.smtp.starttls.enable";
    public static final String MAIL_SMTP_STARTTLS_REQIRED = "mail.smtp.starttls.required";
    public static final String TRUE = "true";
    public static final String BASIC_PREFIX = "Basic ";
    public static final String CREDENTIALS_SEPARATOR = ":";
    public static final String CLIENT_VCREDENTIALS = "client_credentials";
    public static final String SUBACCOUNT_DESTINATIONS_SEGMENT = "subaccountDestinations";
    public static final String SERVICE_MANAGER_RETURNED_EMPTY_BODY_FOR_INSTANCE_CREATION =
            "Service Manager returned empty body for instance creation: ";
    public static final String SERVICE_MANAGER_RETURNED_INSTANCE_RESPONSE_WITHOUT_ID =
            "Service Manager returned instance response without id: ";
    public static final String SERVICE_MANAGER_RETURNED_EMPTY_BODY_FOR_BINDING_CREATION =
            "Service Manager returned empty body for binding creation: ";
    public static final String SERVICE_MANAGER_RETURNED_BINDING_RESPONSE_WITHOUT_ID =
            "Service Manager returned binding response without id: ";
    public static final String SERVICE_MANAGER_INSTANCE_ID_MUST_NOT_BE_BLANK =
            "Service Manager instanceId must not be blank";
    public static final String SERVICE_MANAGER_CREATE_INSTANCE_REQUEST_MUST_NOT_BE_NULL =
            "Service Manager create instance request must not be null";
    public static final String SERVICE_MANAGER_INSTANCE_NAME_IS_MISSING =
            "Service Manager instance name is missing";
    public static final String SERVICE_MANAGER_SERVICE_PLAN_ID_IS_MISSING =
            "Service Manager service_plan_id is missing";
    public static final String SERVICE_MANAGER_SPACE_GUID_IS_MISSING =
            "Service Manager space_guid is missing";
    public static final String SERVICE_MANAGER_CREATE_BINDING_REQUEST_MUST_NOT_BE_NULL =
            "Service Manager create binding request must not be null";
    public static final String SERVICE_MANAGER_BINDING_NAME_IS_MISSING =
            "Service Manager binding name is missing";
    public static final String SERVICE_MANAGER_SERVICE_INSTANCE_ID_IS_MISSING =
            "Service Manager service_instance_id is missing";
    public static final String INSTANCE = "instance";
    public static final String FAILED_TO_QUERY_SERVICE_INSTANCES =
            "Failed to query service instances: ";
    public static final String BINDING = "binding";
    public static final String TIMED_OUT_WAITING_FOR_BINDING_CREDENTIALS =
            "Timed out waiting for binding credentials: ";
    public static final String FAILED_TO_QUERY_SERVICE_BINDINGS =
            "Failed to query service bindings: ";
    public static final String TWO_POINTS = ":";
    public static final String POLLING_INTERRUPTED_FOR =
            "Polling interrupted for ";
    public final static String UNKNOW_UNWRAP_TYPE="Unknown unwrap type: ";
    public static final String DB_URL = "db_url";
    public static final String DB_USERNAME = "db_username";
    public static final String DB_PASSWORD = "db_password";
    public static final String SCHEMA_NAME = "schema_name";
    public static final String DRIVER_CLASS_NAMING = "driver_class_name";
    public static final String INTERRUPTED_WHILE_RETRYING_SERVICE_MANAGER_INSTANCE_DELETE =
            "Interrupted while retrying Service Manager instance delete: ";
    public static final String QUESTION_MARK = "?";
    public static final String AND_MARK = "&";
    public static final String RECIEVED_SAAS_DEPENDENCIES_CALLBACK= "Received SaaS dependencies callback";
    public static final String SAAS_DEPENDENCIES_CALLBACK_FINISHED_SUCCESSFULLY= "SaaS dependencies callback finished successfully";
    public static final String SAAS_DEPENDENCIES_CALLBACK_FAILED= "SaaS dependencies callback failed";
    public static final String SAAS_DEPENDENCIES_REQUESTED = "SaaS dependencies requested";
    public static final String HTTP = "HTTP";
    public static final String INTERNET = "Internet";
    public static final String NO_AUTHENTICATION = "NoAuthentication";

    private Text() {}

}
