package com.example.lms.applicationinfo.service;

import com.example.lms.applicationinfo.dto.ApplicationInfoResponse;
import com.example.lms.applicationinfo.model.XsuaaCredentials;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class ApplicationInfoService {

    private static final String OAUTH_TOKEN_PATH = "/oauth/token";

    private final XsuaaBindingService xsuaaBindingService;

    public ApplicationInfoResponse getApplicationInfo() {
        XsuaaCredentials xcredentials = xsuaaBindingService.readCredentials();

        String tokenUrl = xcredentials.url() + OAUTH_TOKEN_PATH;

        return ApplicationInfoResponse.builder()
                .tokenUrl(tokenUrl)
                .clientId(xcredentials.clientid())
                .clientSecret(xcredentials.clientsecret())
                .build();
    }
}