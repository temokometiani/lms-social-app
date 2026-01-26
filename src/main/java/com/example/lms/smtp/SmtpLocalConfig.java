package com.example.lms.smtp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local")
public class SmtpLocalConfig {

    @Bean
    public SmtpCredentialsProvider smtpCredentialsProvider(
            MailProperties mailProperties,
            @Value("${app.mail.from:no-reply@lms.local}") String from
    ) {
        return () -> new SmtpCredentials(
                require(mailProperties.getHost(), "spring.mail.host"),
                mailProperties.getPort(),
                require(mailProperties.getUsername(), "spring.mail.username"),
                require(mailProperties.getPassword(), "spring.mail.password"),
                from
        );
    }

    private static String require(String value, String key) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required config: " + key);
        }
        return value;
    }
}

