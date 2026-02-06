package com.example.lms.btp.util;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class AuthUtils {

    private static final String BASIC_PREFIX = "Basic ";
    private static final String CREDENTIALS_SEPARATOR = ":";

    private AuthUtils() {}

    public static String basicAuth(String username, String password) {
        String token = Base64.getEncoder()
                .encodeToString((username + CREDENTIALS_SEPARATOR + password).getBytes(StandardCharsets.UTF_8));
        return BASIC_PREFIX + token;
    }
}
