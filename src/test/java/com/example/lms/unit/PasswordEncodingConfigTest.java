package com.example.lms.unit;

import com.example.lms.config.security.PasswordEncodingConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordEncodingConfigTest {

    @Test
    void passwordEncoder_returnsBCrypt() {
        PasswordEncodingConfig config = new PasswordEncodingConfig();

        PasswordEncoder encoder = config.passwordEncoder();

        assertThat(encoder).isInstanceOf(BCryptPasswordEncoder.class);
        assertThat(encoder.matches("pass", encoder.encode("pass"))).isTrue();
    }
}