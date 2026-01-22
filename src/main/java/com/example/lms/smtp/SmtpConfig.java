//package com.example.lms.smtp;
//
//import org.springframework.beans.factory.ObjectProvider;
//import org.springframework.boot.autoconfigure.mail.MailProperties;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.Profile;
//import org.springframework.mail.javamail.JavaMailSender;
//import org.springframework.mail.javamail.JavaMailSenderImpl;
//
//import java.util.Properties;
//
//@Configuration
//public class SmtpConfig {
//
//    /**
//     * LOCAL: use Spring Boot MailProperties from application-local.yml
//     */
//    @Bean
//    @Profile("local")
//    public JavaMailSender localMailSender(MailProperties mailProperties) {
//        JavaMailSenderImpl sender = new JavaMailSenderImpl();
//        sender.setHost(mailProperties.getHost());
//        sender.setPort(mailProperties.getPort());
//        sender.setUsername(mailProperties.getUsername());
//        sender.setPassword(mailProperties.getPassword());
//
//        Properties props = sender.getJavaMailProperties();
//        // defaults
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//
//        return sender;
//    }
//
//
//    @Bean
//    @Profile("cloud")
//    public JavaMailSender cloudMailSender(SmtpCredentialsProvider smtpCredentialsProvider) {
//        SmtpCredentials c = smtpCredentialsProvider.get();
//
//        JavaMailSenderImpl sender = new JavaMailSenderImpl();
//        sender.setHost(c.host());
//        sender.setPort(c.port());
//        sender.setUsername(c.username());
//        sender.setPassword(c.password());
//
//        Properties props = sender.getJavaMailProperties();
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//
//        return sender;
//    }
//}
