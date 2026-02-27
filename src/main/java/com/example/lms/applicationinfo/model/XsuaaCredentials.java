package com.example.lms.applicationinfo.model;

public record XsuaaCredentials(
        String url,
        String clientid,
        String clientsecret
) {}