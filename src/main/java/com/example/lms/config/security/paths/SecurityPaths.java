package com.example.lms.config.security.paths;

public final class SecurityPaths {

    public static final String ACTUATOR_ALL = "/actuator/**";
    public static final String ACTUATOR_HEALTH = "/actuator/health";
    public static final String ACTUATOR_HEALTH_DETAILED = "/actuator/health/**";
    public static final String APPLICATION_INFO = "/api/v1/application-info";
    public static final String CALLBACK_ALL = "/callback/**";

    private SecurityPaths() {}
}
