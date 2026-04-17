//package com.example.lms.btp.featureflags;
//
//import org.springframework.context.annotation.Profile;
//import org.springframework.stereotype.Service;
//
//@Service
//@Profile("local")
//public class LocalFeatureFlagsService implements FeatureFlagsService {
//
//    private static final String SMTP_DESTINATION_ENABLED="SMTP_DESTINATION_ENABLED";
//
//    @Override
//    public boolean isEnabled(String key) {
//        return Boolean.parseBoolean(System.getenv(SMTP_DESTINATION_ENABLED));
//    }}
