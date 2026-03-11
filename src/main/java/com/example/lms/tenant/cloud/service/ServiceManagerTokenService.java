package com.example.lms.tenant.cloud.service;

import com.example.lms.tenant.cloud.config.properties.ServiceManagerProperties;
import com.example.lms.tenant.cloud.dto.ServiceManagerTokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import static java.util.Objects.isNull;

@Service
@Profile("cloud")
@RequiredArgsConstructor
public class ServiceManagerTokenService {

    private static final String GRANT_TYPE = "grant_type";
    private static final String CLIENT_CREDENTIALS = "client_credentials";
    private static final String AUTHORIZATION = "Authorization";
    private static final String BASIC = "Basic ";

    private final ServiceManagerProperties serviceManagerProperties;
    private final RestTemplate restTemplate;

    public String getAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set(AUTHORIZATION, BASIC + basicAuthValue());

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add(GRANT_TYPE, CLIENT_CREDENTIALS);

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        ResponseEntity<ServiceManagerTokenResponse> response = restTemplate.exchange(
                serviceManagerProperties.tokenUrl(),
                HttpMethod.POST,
                request,
                ServiceManagerTokenResponse.class
        );

        ServiceManagerTokenResponse tokenResponse = response.getBody();

        if (isNull(tokenResponse) || isNull(tokenResponse.accessToken()) || tokenResponse.accessToken().isBlank()) {
            throw new IllegalStateException("Failed to obtain Service Manager access token");
        }

        return tokenResponse.accessToken();
    }

    private String basicAuthValue() {
        String value = serviceManagerProperties.clientId() + ":" + serviceManagerProperties.clientSecret();
        return java.util.Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}