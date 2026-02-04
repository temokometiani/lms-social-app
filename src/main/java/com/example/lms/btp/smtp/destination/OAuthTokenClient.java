package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.destination.dto.OAuthTokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static java.util.Objects.isNull;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class OAuthTokenClient {

    private static final String TOKEN_PATH = "/oauth/token";
    private static final String BASIC_PREFIX = "Basic ";
    private static final String CREDENTIALS_SEPARATOR = ":";

    private final RestClient restClient;

    public String getClientCredentialsToken(String xsuaaUrl, String clientId, String clientSecret) {

        String tokenUrl = UriComponentsBuilder
                .fromUriString(xsuaaUrl)
                .path(TOKEN_PATH)
                .build(true)
                .toUriString();

        String basic = Base64.getEncoder()
                .encodeToString((clientId + CREDENTIALS_SEPARATOR + clientSecret).getBytes(StandardCharsets.UTF_8));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        OAuthTokenResponse response = restClient.post()
                .uri(tokenUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header(HttpHeaders.AUTHORIZATION, BASIC_PREFIX + basic)
                .body(form)
                .retrieve()
                .body(OAuthTokenResponse.class);

        if (isNull(response) || isNull(response.accessToken()) || response.accessToken().isBlank()) {
            throw new IllegalStateException("XSUAA token response has no access_token");
        }

        return response.accessToken();
    }
}
