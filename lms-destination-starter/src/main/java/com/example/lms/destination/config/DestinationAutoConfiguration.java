package com.example.lms.destination.config;

import com.example.lms.destination.auth.CurrentJwtTokenService;
import com.example.lms.destination.auth.OAuthTokenClient;
import com.example.lms.destination.client.DestinationServiceClient;
import com.example.lms.destination.service.DestinationService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestClient;

@AutoConfiguration
@EnableConfigurationProperties(DestinationServiceProperties.class)
public class DestinationAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestClient destinationRestClient() {
        return RestClient.builder().build();
    }

    @Bean
    @ConditionalOnMissingBean
    public CurrentJwtTokenService currentJwtTokenService() {
        return new CurrentJwtTokenService();
    }

    @Bean
    @ConditionalOnMissingBean
    public OAuthTokenClient oAuthTokenClient(
            RestClient destinationRestClient,
            DestinationServiceProperties properties,
            CurrentJwtTokenService currentJwtTokenService
    ) {
        return new OAuthTokenClient(destinationRestClient, properties, currentJwtTokenService);
    }

    @Bean
    @ConditionalOnMissingBean
    public DestinationServiceClient destinationServiceClient(
            RestClient destinationRestClient
    ) {
        return new DestinationServiceClient(destinationRestClient);
    }

    @Bean
    @ConditionalOnMissingBean
    public DestinationService destinationService(
            DestinationServiceClient destinationServiceClient,
            OAuthTokenClient oAuthTokenClient,
            CurrentJwtTokenService currentJwtTokenService,
            DestinationServiceProperties properties
    ) {
        return new DestinationService(
                destinationServiceClient,
                oAuthTokenClient,
                currentJwtTokenService,
                properties
        );
    }
}