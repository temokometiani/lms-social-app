package com.example.lms.mail;

import com.example.lms.config.MailProperties;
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
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "true")
@Service
@RequiredArgsConstructor
public class EmailSender {

    private final JavaMailSender mailSender;
    private final MailProperties mailProperties;

    /**
     * Sends email asynchronously using custom "mailExecutor" pool.
     * Uses JavaMailSender (Mailtrap SMTP).
     */
    @Async("mailExecutor")
    public void sendAsync(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            helper.setFrom(mailProperties.getFrom());
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, false);

            mailSender.send(message);

            log.info("Email SENT to={} subject='{}' thread={}",
                    to, subject, Thread.currentThread().getName());
        } catch (Exception ex) {
            log.error("Email FAILED to={} subject='{}'", to, subject, ex);
        }
    }
}

