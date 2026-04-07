package com.example.lms.config.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.cache")
public record CacheProperties(
        FeatureFlags featureFlags,
        SmtpDestination smtpDestination
) {

    public record FeatureFlags(
            long maximumSize,
            long expireAfterWriteSeconds
    ) {}

    public record SmtpDestination(
            long maximumSize,
            long expireAfterWriteMinutes
    ) {}
}
