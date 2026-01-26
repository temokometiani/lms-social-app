package com.example.lms.smtp;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.Properties;

public class SmtpMailSenderFactory {

    public JavaMailSender create(SmtpCredentials creds) {
        JavaMailSenderImpl sender = new JavaMailSenderImpl();
        sender.setHost(creds.host());
        sender.setPort(creds.port());
        sender.setUsername(creds.username());
        sender.setPassword(creds.password());

        Properties props = sender.getJavaMailProperties();
        // props.put("mail.smtp.auth", "true");
        // enable if  SMTP needs it

        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");

        return sender;
    }
}
