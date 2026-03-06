package com.example.lms.util.text;

public class Text {

    public static final String VCAP_SERVICES = "VCAP_SERVICES";
    public static final String SERVICE_LABEL = "xsuaa";
    public static final String VCAP_SERVICE_IS_EMPTY = "VCAP_SERVICES is empty. App is not running on Cloud Foundry or XSUAA not bound.";
    public static final String NO_XSUAA_FOUNDED = "No 'xsuaa' service found in VCAP_SERVICES.";
    public static final String CREDENTIALS = "credentials";
    public static final String XSUAA_NO_CREDENTIALS = "XSUAA service has no credentials in VCAP_SERVICES.";
    public static final String FAILED_TO_PARSE_XSUUA_FROM_VCAP = "Failed to parse XSUAA credentials from VCAP_SERVICES";
    public static final String MISSING_XSUAA_CREDENTIAL = "Missing XSUAA credential :";
    public static final String URL = "url";
    public static final String CLIENTID = "clientid";
    public static final String CLIENTSECRET = "clientsecret";
    public static final String HTTPS_SCHEME = "https://";
    public static final String SUBSCRIPTION_REQUESTBODY_MISSING = "Subscription request body is missing";
    public static final String MISSING_TENANT_SUBDOMAIN = "Missing tenant subdomain (subscribedSubdomain/subdomain)";
    public static final String SLASH = "/";
    public static final String DASH = "-";
    public static final String POINT = ".";
    public static final String EMPTY = "";

    private Text() {}

}
