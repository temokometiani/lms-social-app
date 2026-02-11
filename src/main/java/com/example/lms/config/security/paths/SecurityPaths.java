package com.example.lms.config.security.paths;

public final class SecurityPaths {

    public static final String ACTUATOR_ALL = "/actuator/**";
    public static final String ACTUATOR_HEALTH = "/actuator/health";
    public static final String ACTUATOR_HEALTH_DETAILED = "/actuator/health/**";

    private SecurityPaths() {}
}
