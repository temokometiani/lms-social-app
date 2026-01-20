package com.example.lms.smtp;


public record DestinationBindingCredentials(
        String clientid,
        String clientsecret,
        String url,
        String uri
) {}