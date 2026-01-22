package com.example.lms.featureflags;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeatureFlagConfig {

    @Bean
    public FeatureFlagService featureFlagService() {
        return new EnvFeatureFlagService();
    }
}
