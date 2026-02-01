package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.featureflags.FeatureFlagsService;
import com.example.lms.btp.smtp.FeatureFlagBasedSmtpCredentialsProvider;
import com.example.lms.btp.smtp.SmtpCredentialsProvider;
import com.example.lms.btp.smtp.vcap.UpsSmtpCredentialsProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("cloud")
public class SmtpDestinationConfig {

    @Bean
    public SmtpCredentialsProvider smtpCredentialsProvider(
            FeatureFlagsService featureFlagsService,
            DestinationSmtpCredentialsProvider destinationProvider,
            UpsSmtpCredentialsProvider upsProvider,
            @Value("${app.smtp.feature-flag-key}") String flagKey
    ) {
        return new FeatureFlagBasedSmtpCredentialsProvider(
                featureFlagsService,
                flagKey,
                destinationProvider,
                upsProvider
        );
    }
}
