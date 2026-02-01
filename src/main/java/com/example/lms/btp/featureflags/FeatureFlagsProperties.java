package com.example.lms.btp.featureflags;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;

@ConfigurationProperties(prefix = "app.feature-flags")
public record FeatureFlagsProperties(
        URI uri,
        String username,
        String password
) {}

