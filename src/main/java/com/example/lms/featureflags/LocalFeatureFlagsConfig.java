package com.example.lms.featureflags;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("local")
public class LocalFeatureFlagsConfig {

    @Bean
    public FeatureFlagService featureFlagService() {
        return flagName -> "true".equalsIgnoreCase(System.getenv("SMTP_DESTINATION_ENABLED"));
    }
}
