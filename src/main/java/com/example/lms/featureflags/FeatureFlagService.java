package com.example.lms.featureflags;

public interface FeatureFlagService {
    boolean isEnabled(String key);
}
