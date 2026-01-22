package com.example.lms.smtp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SmtpFactoryConfig {

    @Bean
    public SmtpMailSenderFactory smtpMailSenderFactory() {
        return new SmtpMailSenderFactory();
    }
}
