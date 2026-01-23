package com.example.lms.smtp.destination;

import com.example.lms.featureflags.FeatureFlagService;
import com.example.lms.smtp.FeatureFlagBasedSmtpCredentialsProvider;
import com.example.lms.smtp.SmtpCredentialsProvider;
import com.example.lms.smtp.vcap.VcapSmtpCredentialsProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
@Profile("cloud")
public class SmtpDestinationConfig {

//    @Bean
//    public RestClient restClient(RestClient.Builder builder) {
//        return builder.build();
//    }

    @Bean
    public VcapServicesDestinationBindingReader vcapReader(ObjectMapper objectMapper) {
        return new VcapServicesDestinationBindingReader(objectMapper);
    }

    @Bean
    public OAuthTokenClient tokenClient(RestClient restClient, ObjectMapper objectMapper) {
        return new OAuthTokenClient(restClient, objectMapper);
    }

    @Bean
    public DestinationServiceClient destinationClient(RestClient restClient) {
        return new DestinationServiceClient(restClient);
    }

    @Bean
    public DestinationSmtpCredentialsProvider destinationProvider(
            VcapServicesDestinationBindingReader reader,
            OAuthTokenClient tokenClient,
            DestinationServiceClient destinationClient,
            @Value("${app.smtp.destination-name}") String destinationName
    ) {
        return new DestinationSmtpCredentialsProvider(
                reader, tokenClient, destinationClient, destinationName
        );
    }

    @Bean
    public VcapSmtpCredentialsProvider upsProvider(
            ObjectMapper objectMapper,
            @Value("${app.smtp.ups-name}") String upsName
    ) {
        return new VcapSmtpCredentialsProvider(objectMapper, upsName);
    }

    //  FINAL PROVIDER
    @Bean
    public SmtpCredentialsProvider smtpCredentialsProvider(
            FeatureFlagService featureFlagService,
            DestinationSmtpCredentialsProvider destinationProvider,
            VcapSmtpCredentialsProvider upsProvider,
            @Value("${app.smtp.feature-flag-key}") String flagKey
    ) {
        return new FeatureFlagBasedSmtpCredentialsProvider(
                featureFlagService,
                flagKey,
                destinationProvider,
                upsProvider
        );
    }
}
