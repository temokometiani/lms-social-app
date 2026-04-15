package com.example.lms.destination.support;

public final class DestinationConstants {
    public static final String DESTINATION_CONFIGURATION_SEGMENT = "destination-configuration";
    public static final String API_VERSION_V1_SEGMENT = "v1";
    public static final String SUBACCOUNT_DESTINATIONS_SEGMENT = "subaccountDestinations";

    public static final String DESTINATION_NOT_FOUND = "Destination not found: ";

    public static final String XSUAA_TOKEN_RESPONSE_IS_NULL =
            "XSUAA token response is null";
    public static final String XSUAA_TOKEN_RESPOSE_HAS_NO_ACCESS_TOKEN =
            "XSUAA token response has no access_token";
    public static final String XSUAA_TOKEN_RESPONSE_HAS_BLANK_ACCESS_TOKEN =
            "XSUAA token response has blank access_token";

    public static final String STATUS_CREATED = "CREATED";
    public static final String STATUS_DELETED = "DELETED";

    private DestinationConstants() {}
}