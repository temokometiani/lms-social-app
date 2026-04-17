package com.example.lms.btp.smtp;

import com.example.lms.btp.destination.DestinationSmtpApiClient;
import com.example.lms.featureflags.service.FeatureFlagsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@Profile("cloud")
@Primary
@RequiredArgsConstructor
public class FeatureFlagBasedSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private final FeatureFlagsService featureFlagsService;
    private final DestinationSmtpApiClient destinationSmtpApiClient;
    private final SmtpCredentials credentials;

    @Value("${app.smtp.feature-flag-key}")
    private String flagKey;

    @Value("${app.smtp.destination-name}")
    private String destinationName;

    @Override
    public SmtpCredentials get() {
        boolean useDestination = featureFlagsService.isEnabled(flagKey);

        if (useDestination) {
            log.info("Feature flag '{}' is ENABLED -> using Destination SMTP credentials", flagKey);
            return destinationSmtpApiClient.getSubscriberDestinationByName(destinationName);
        }

        log.info("Feature flag '{}' is DISABLED -> using UPS(Vcap) SMTP credentials", flagKey);
        return credentials;
    }
}