package com.example.lms.btp.util;

import com.example.lms.util.text.Text;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class AuthUtils {

    private AuthUtils() {}

    public static String basicAuth(String username, String password) {
        String token = Base64.getEncoder()
                .encodeToString((username + Text.CREDENTIALS_SEPARATOR + password).getBytes(StandardCharsets.UTF_8));
        return Text.BASIC_PREFIX + token;
    }
}
