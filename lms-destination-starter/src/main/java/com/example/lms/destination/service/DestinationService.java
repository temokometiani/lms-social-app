package com.example.lms.destination.service;

import com.example.lms.destination.auth.CurrentJwtTokenService;
import com.example.lms.destination.auth.OAuthTokenClient;
import com.example.lms.destination.client.DestinationServiceClient;
import com.example.lms.destination.config.DestinationServiceProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class DestinationService {

    private final DestinationServiceClient destinationServiceClient;
    private final OAuthTokenClient oAuthTokenClient;
    private final CurrentJwtTokenService currentJwtTokenService;
    private final DestinationServiceProperties properties;

}