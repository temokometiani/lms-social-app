package com.example.lms.btp.featureflags;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("local")
public class LocalFeatureFlagsService implements FeatureFlagsService {

    @Override
    public boolean isEnabled(String key) {
        return "true".equalsIgnoreCase(System.getenv("SMTP_DESTINATION_ENABLED"));
    }
}
