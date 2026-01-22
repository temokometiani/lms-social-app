package com.example.lms.featureflags;

public class EnvFeatureFlagService implements FeatureFlagService {

    @Override
    public boolean isEnabled(String flagName) {
        String val = System.getenv("SMTP_DESTINATION_ENABLED");
        return "true".equalsIgnoreCase(val);
    }
}
