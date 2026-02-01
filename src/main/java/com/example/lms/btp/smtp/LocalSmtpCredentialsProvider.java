package com.example.lms.btp.smtp;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("local")
public class LocalSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final SmtpCredentials props;

    public LocalSmtpCredentialsProvider(SmtpCredentials props) {
        this.props = props;
    }

    @Override
    public SmtpCredentials get() {
        return props;
    }
}
