package com.example.lms.util.text;

public final class SecurityConstants {
    public static final String AUTHORITIES = "authorities";
    public static final String CLAIM_ZID = "zid";
    public static final String CLAIM_SUBDOMAIN = "subdomain";

    public static final String AUTH_IS_MISSING_IN_SECURITY_CONTEXT =
            "Authentication is missing in security context";
    public static final String AUTH_PRINCIPAL_IS_NOT_A_JWT =
            "Authenticated principal is not a Jwt";
    public static final String JWT_TOKEN_VALUE_IS_MISSING =
            "JWT token value is missing";
    public static final String JWT_TOKEN_VALUE_IS_BLANK =
            "JWT token value is blank";
    public static final String MISSING_TENANT_HEADER =
            "Missing X-TENANT-ID header";

    private SecurityConstants() {}
}