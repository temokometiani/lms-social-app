package com.example.lms.featureflags.support;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class AuthUtils {

    private AuthUtils() {
    }

    public static String basicAuth(String username, String password) {
        String credentials = username + ":" + password;
        String encoded = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        return "Basic " + encoded;
    }
}