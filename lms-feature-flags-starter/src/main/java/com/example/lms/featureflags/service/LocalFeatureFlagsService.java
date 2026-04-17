package com.example.lms.featureflags.service;

public class LocalFeatureFlagsService implements FeatureFlagsService {

    private static final String SMTP_DESTINATION_ENABLED = "SMTP_DESTINATION_ENABLED";

    @Override
    public boolean isEnabled(String key) {
        return Boolean.parseBoolean(System.getenv(SMTP_DESTINATION_ENABLED));
    }
}