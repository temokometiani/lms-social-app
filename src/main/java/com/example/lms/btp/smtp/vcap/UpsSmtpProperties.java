package com.example.lms.btp.smtp.vcap;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.validation.annotation.Validated;

@Validated
@Profile("cloud")
@ConfigurationProperties(prefix = "app.smtp.ups")
public record UpsSmtpProperties(
        @NotBlank
        String host,

        int port,

        @NotBlank
        String user,

        @NotBlank
        String password,

        @NotBlank
        String from
) {}
