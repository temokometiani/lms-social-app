package com.example.lms.destination.support;

public final class ServiceManagerConstants {
    public static final String INSTANCES_PATH = "/v1/service_instances";
    public static final String BINDINGS_PATH = "/v1/service_bindings";

    public static final String INSTANCE_PREFIX = "tenant-hana-";
    public static final String BINDING_PREFIX = "tenant-binding-";

    public static final String GRANT_TYPE = "grant_type";
    public static final String CLIENT_CREDENTIALS = "client_credentials";

    public static final String FAILED_TO_CREATE_HANA_SERVICE_INSTANCE =
            "Failed to create tenant HANA service instance";
    public static final String FAILED_TO_CREATE_TENANT_HANA_SERVICE_BINDING =
            "Failed to create tenant HANA service binding";
    public static final String FAILED_TO_OBTAIN_SERVICE_MANAGER_ACCESS_TOKEN =
            "Failed to obtain Service Manager access token";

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

    public static final String SERVICE_MANAGER_BINDING_RESPONSE_MUST_NOT_BE_NULL =
            "Service Manager binding response must not be null";

    public static final String FAILED_TO_QUERY_SERVICE_INSTANCES =
            "Failed to query service instances: ";
    public static final String FAILED_TO_QUERY_SERVICE_BINDINGS =
            "Failed to query service bindings: ";

    public static final String INTERRUPTED_WHILE_RETRYING_SERVICE_MANAGER_INSTANCE_DELETE =
            "Interrupted while retrying Service Manager instance delete: ";
    public static final String POLLING_INTERRUPTED_FOR =
            "Polling interrupted for ";

    public static final String INSTANCE = "instance";
    public static final String BINDING = "binding";
    public static final String TIMED_OUT_WAITING_FOR_BINDING_CREDENTIALS =
            "Timed out waiting for binding credentials: ";

    public static final int INSTANCE_POLL_MAX_ATTEMPTS = 15;
    public static final int BINDING_POLL_MAX_ATTEMPTS = 5;
    public static final long POLL_SLEEP_MS = 7000L;

    private ServiceManagerConstants() {}
}