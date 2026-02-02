package com.example.lms.btp.smtp.vcap;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.smtp.ups")
public record CloudUpsSmtpProperties(
        String host,
        int port,
        String user,
        String password,
        String from
) {}
