package com.example.lms.btp.smtp;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("email")
public record SmtpCredentials(
        @NotBlank String host,
        int port,
        @NotBlank String username,
        @NotNull String password,
        @NotBlank String from
) {}
