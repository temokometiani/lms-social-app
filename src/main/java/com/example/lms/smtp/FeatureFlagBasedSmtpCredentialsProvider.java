package com.example.lms.smtp;

import com.example.lms.featureflags.FeatureFlagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

public class FeatureFlagBasedSmtpCredentialsProvider implements SmtpCredentialsProvider {

    private static final Logger log = LoggerFactory.getLogger(FeatureFlagBasedSmtpCredentialsProvider.class);

    private final FeatureFlagService featureFlagService;
    private final String flagKey;

    private final SmtpCredentialsProvider destinationProvider;
    private final SmtpCredentialsProvider upsProvider;

    public FeatureFlagBasedSmtpCredentialsProvider(
            FeatureFlagService featureFlagService,
            String flagKey,
            SmtpCredentialsProvider destinationProvider,
            SmtpCredentialsProvider upsProvider
    ) {
        this.featureFlagService = Objects.requireNonNull(featureFlagService);
        this.flagKey = Objects.requireNonNull(flagKey);
        this.destinationProvider = Objects.requireNonNull(destinationProvider);
        this.upsProvider = Objects.requireNonNull(upsProvider);
    }

    @Override
    public SmtpCredentials get() {
        boolean useDestination = featureFlagService.isEnabled(flagKey);

        if (useDestination) {
            log.info("Feature flag '{}' is ENABLED -> using Destination SMTP credentials", flagKey);
            return destinationProvider.get();
        }

        log.info("Feature flag '{}' is DISABLED -> using UPS(Vcap) SMTP credentials", flagKey);
        return upsProvider.get();
    }
}
