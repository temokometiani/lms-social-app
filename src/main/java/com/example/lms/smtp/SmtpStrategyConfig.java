package com.example.lms.smtp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
public class SmtpStrategyConfig {

    /**
     * LOCAL: build SmtpCredentials from spring.mail.* (application-local.yml)
     */
    @Bean
    public SmtpCredentialsProvider localSmtpCredentialsProvider(
            MailProperties mailProperties,
            @Value("${app.mail.from:no-reply@lms.local}") String from
    ) {
        return () -> new SmtpCredentials(
                mailProperties.getHost(),
                mailProperties.getPort(),
                mailProperties.getUsername(),
                mailProperties.getPassword(),
                from
        );
    }
}
