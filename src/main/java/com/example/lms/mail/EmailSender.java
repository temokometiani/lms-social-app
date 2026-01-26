package com.example.lms.mail;

import com.example.lms.config.MailProperties;
import com.example.lms.smtp.SmtpCredentials;
import com.example.lms.smtp.SmtpCredentialsProvider;
import com.example.lms.smtp.SmtpMailSenderFactory;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
public class EmailSender {

    private final SmtpCredentialsProvider smtpCredentialsProvider;
    private final SmtpMailSenderFactory smtpMailSenderFactory;
    private final MailProperties mailProperties;

    @Async("mailExecutor")
    public void sendAsync(String to, String subject, String body) {
        try {
            SmtpCredentials creds = smtpCredentialsProvider.get();
            JavaMailSender mailSender = smtpMailSenderFactory.create(creds);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            helper.setFrom(creds.from()); // IMPORTANT: use creds.from() or your MailProperties if you prefer
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);

            mailSender.send(message);

            log.info("Email SENT to={} subject='{}' smtpHost={} thread={}",
                    to, subject, creds.host(), Thread.currentThread().getName());
        } catch (Exception ex) {
            log.error("Email FAILED to={} subject='{}'", to, subject, ex);
        }
    }
}
