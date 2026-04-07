package com.example.lms.saas.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "saas.approuter")
public record SaasAppRouterProperties(
        String appName,
        String domain,
        String step2Endpoint
) {}