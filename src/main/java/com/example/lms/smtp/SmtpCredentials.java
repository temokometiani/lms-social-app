package com.example.lms.smtp;

public record SmtpCredentials (
    String host,
    int port,
    String username,
    String password,
    String from
){}
