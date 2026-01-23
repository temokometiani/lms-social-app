//package com.example.lms.featureflags;
//
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Service;
//
//@Service
//@Profile("cloud")
//public class EnvFeatureFlagService implements FeatureFlagService {
//
//    @Override
//    public boolean isEnabled(String flagName) {
//        return "true".equalsIgnoreCase(System.getenv("SMTP_DESTINATION_ENABLED"));
//    }
//}
