package com.example.lms.destination.auth;

import com.example.lms.destination.config.DestinationServiceProperties;
import com.example.lms.destination.dto.OAuthTokenDto;
import com.example.lms.destination.support.AuthUtils;
import com.example.lms.destination.support.DestinationConstants;
import com.example.lms.destination.support.HttpConstants;
import com.example.lms.destination.support.ServiceManagerConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import static java.util.Objects.isNull;

@RequiredArgsConstructor
public class OAuthTokenClient {

    private final RestClient restClient;
    private final DestinationServiceProperties properties;
    private final CurrentJwtTokenService currentJwtTokenService;

    public String getProviderToken(String url, String clientId, String clientSecret) {
        String tokenUrl = UriComponentsBuilder
                .fromUriString(url)
                .path(HttpConstants.OAUTH_TOKEN_PATH)
                .build(true)
                .toUriString();

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add(ServiceManagerConstants.GRANT_TYPE, ServiceManagerConstants.CLIENT_CREDENTIALS);

        OAuthTokenDto response = restClient.post()
                .uri(tokenUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header(HttpHeaders.AUTHORIZATION, AuthUtils.basicAuth(clientId, clientSecret))
                .body(form)
                .retrieve()
                .body(OAuthTokenDto.class);

        if (isNull(response)) {
            throw new IllegalStateException(DestinationConstants.XSUAA_TOKEN_RESPONSE_IS_NULL);
        }

        if (isNull(response.accessToken())) {
            throw new IllegalStateException(DestinationConstants.XSUAA_TOKEN_RESPOSE_HAS_NO_ACCESS_TOKEN);
        }

        if (response.accessToken().isBlank()) {
            throw new IllegalStateException(DestinationConstants.XSUAA_TOKEN_RESPONSE_HAS_BLANK_ACCESS_TOKEN);
        }

        return response.accessToken();
    }

    public String getSubscriberToken() {
        return currentJwtTokenService.getRequiredTokenValue();
    }
}