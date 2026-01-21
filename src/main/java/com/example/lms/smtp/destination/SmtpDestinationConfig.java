package com.example.lms.smtp.destination;

import com.example.lms.smtp.SmtpCredentialsProvider;
import com.example.lms.smtp.SmtpDestinationProvider;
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

    @Bean
    public RestClient restClient(RestClient.Builder builder) {
        return builder.build();
    }

    @Bean
    public VcapServicesDestinationBindingReader vcapServicesDestinationBindingReader(ObjectMapper objectMapper) {
        return new VcapServicesDestinationBindingReader(objectMapper);
    }

    @Bean
    public OAuthTokenClient oAuthTokenClient(RestClient restClient, ObjectMapper objectMapper) {
        return new OAuthTokenClient(restClient, objectMapper);
    }

    @Bean
    public DestinationServiceClient destinationServiceClient(RestClient restClient) {
        return new DestinationServiceClient(restClient);
    }

    @Bean
    public DestinationSmtpCredentialsProvider destinationSmtpCredentialsProvider(
            VcapServicesDestinationBindingReader reader,
            OAuthTokenClient tokenClient,
            DestinationServiceClient destinationClient,
            @Value("${app.smtp.destination-name:SMTP_SERVER_DEST}") String destinationName
    ) {
        return new DestinationSmtpCredentialsProvider(reader, tokenClient, destinationClient, destinationName);
    }

    @Bean
    public VcapSmtpCredentialsProvider vcapSmtpCredentialsProvider(
            ObjectMapper objectMapper,
            @Value("${app.smtp.ups-name:lms-smtp}") String upsName
    ) {
        return new VcapSmtpCredentialsProvider(objectMapper, upsName);
    }


    // Final provider used by the app in cloud:

    @Bean
    public SmtpCredentialsProvider smtpCredentialsProvider(
            DestinationSmtpCredentialsProvider destinationProvider,
            VcapSmtpCredentialsProvider vcapProvider
    ) {
        return new SmtpDestinationProvider(destinationProvider, vcapProvider);
    }
}
