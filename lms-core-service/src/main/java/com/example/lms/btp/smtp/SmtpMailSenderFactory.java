package com.example.lms.btp.smtp;

import com.example.lms.util.text.*;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.stereotype.Component;

import java.util.Properties;
import java.util.concurrent.atomic.AtomicReference;

import static java.util.Objects.isNull;

@Component
public class SmtpMailSenderFactory {

    private final AtomicReference<CacheEntry> cache = new AtomicReference<>();

    public JavaMailSender getOrCreate(SmtpCredentials creds) {
        CacheEntry current = cache.get();
        if (!isNull(current) && current.creds.equals(creds)) {
            return current.sender;
        }

        JavaMailSender sender = createNew(creds);
        cache.set(new CacheEntry(creds, sender));
        return sender;
    }

    private JavaMailSender createNew(SmtpCredentials creds) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(creds.host());
        sender.setPort(creds.port());
        sender.setUsername(creds.username());
        sender.setPassword(creds.password());

        Properties props = sender.getJavaMailProperties();
        props.put(MailConstants.MAIL_SMTP_STARTTLS_ENABLED, Boolean.TRUE.toString());
        props.put(MailConstants.MAIL_SMTP_STARTTLS_REQUIRED, Boolean.TRUE.toString());
        return sender;
    }

    private record CacheEntry(SmtpCredentials creds, JavaMailSender sender) {}
}
