package com.example.lms.btp.smtp;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("local")
@RequiredArgsConstructor
public class LocalSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final SmtpCredentials props;

    @Override
    public SmtpCredentials get() {
        return props;
    }
}
