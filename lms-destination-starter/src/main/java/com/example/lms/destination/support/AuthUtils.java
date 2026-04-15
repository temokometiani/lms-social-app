package com.example.lms.destination.support;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class AuthUtils {

    private AuthUtils() {
    }

    public static String basicAuth(String clientId, String clientSecret) {
        String credentials = clientId + ":" + clientSecret;
        String encoded = Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        return HttpConstants.BASIC_PREFIX + encoded;
    }
}