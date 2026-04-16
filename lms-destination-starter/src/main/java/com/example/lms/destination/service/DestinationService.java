package com.example.lms.destination.service;

import com.example.lms.destination.auth.CurrentJwtTokenService;
import com.example.lms.destination.auth.OAuthTokenClient;
import com.example.lms.destination.client.DestinationServiceClient;
import com.example.lms.destination.config.DestinationServiceProperties;
import com.example.lms.destination.dto.DestinationDto;
import com.example.lms.destination.exception.DestinationNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class DestinationService {

    private final DestinationServiceClient destinationServiceClient;
    private final OAuthTokenClient oAuthTokenClient;
    private final CurrentJwtTokenService currentJwtTokenService;
    private final DestinationServiceProperties properties;

    public DestinationDto getRequiredDestination(String destinationName) {
        try {
            String subscriberToken = oAuthTokenClient.getSubscriberToken();

            return destinationServiceClient.getDestination(
                    properties.getDestinationServiceUri(),
                    subscriberToken,
                    destinationName
            );
        } catch (DestinationNotFoundException ex) {
            String providerToken = oAuthTokenClient.getProviderToken(
                    properties.getTokenServiceUri(),
                    properties.getClientId(),
                    properties.getClientSecret()
            );

            return destinationServiceClient.getDestination(
                    properties.getDestinationServiceUri(),
                    providerToken,
                    destinationName
            );
        }
    }
}