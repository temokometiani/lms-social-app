package com.example.lms.tenant.cloud.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "btp.services.service-manager")
public record ServiceManagerProperties(
        String url,
        String tokenUrl,
        String clientId,
        String clientSecret,
        String hanaServicePlanId,
        String spaceGuid
) {
}