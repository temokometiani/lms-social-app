package com.example.lms.btp.smtp;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.smtp")
public record SmtpDestinationProperties(
        String destinationName
) {
}