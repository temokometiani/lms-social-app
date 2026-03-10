package com.example.lms.applicationinfo.config.security.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "btp.services.xsuaa")
public record XsuaaProperties(
        String url,
        String clientId,
        String clientSecret
) {}