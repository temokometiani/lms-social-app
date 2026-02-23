package com.example.lms.unit;

import com.example.lms.btp.util.AuthUtils;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;

class AuthUtilsTest {

    @Test
    void basicAuth_generatesCorrectHeader() {
        String username = "user";
        String password = "pass";

        String header = AuthUtils.basicAuth(username, password);

        String expectedToken = Base64.getEncoder()
                .encodeToString("user:pass".getBytes(StandardCharsets.UTF_8));

        assertThat(header)
                .isEqualTo("Basic " + expectedToken);
    }

    @Test
    void basicAuth_supportsSpecialCharacters_andUtf8() {
        String username = "usér";
        String password = "päss";

        String header = AuthUtils.basicAuth(username, password);

        String expectedToken = Base64.getEncoder()
                .encodeToString("usér:päss".getBytes(StandardCharsets.UTF_8));

        assertThat(header)
                .startsWith("Basic ")
                .isEqualTo("Basic " + expectedToken);
    }

    @Test
    void privateConstructor_isAccessible_forCoverage() throws Exception {
        Constructor<AuthUtils> constructor = AuthUtils.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        constructor.newInstance();
    }
}