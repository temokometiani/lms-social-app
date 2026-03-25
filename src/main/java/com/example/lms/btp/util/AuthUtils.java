package com.example.lms.btp.util;

import com.example.lms.util.text.CommonConstants;
import com.example.lms.util.text.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class AuthUtils {

    private AuthUtils() {}

    public static String basicAuth(String username, String password) {
        String token = Base64.getEncoder()
                .encodeToString((username + CommonConstants.CREDENTIALS_SEPARATOR + password).getBytes(StandardCharsets.UTF_8));
        return HttpConstants .BASIC + token;
    }
}
