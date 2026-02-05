package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.destination.dto.OAuthTokenDto;
import com.example.lms.btp.util.AuthHeaders;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import static java.util.Objects.isNull;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class OAuthTokenClient {

    private static final String TOKEN_PATH = "/oauth/token";

    private final RestClient restClient;

    public String getToken(String url, String clientId, String clientSecret) {

        String tokenUrl = UriComponentsBuilder
                .fromUriString(url)
                .path(TOKEN_PATH)
                .build(true)
                .toUriString();

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        OAuthTokenDto response = restClient.post()
                .uri(tokenUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header(HttpHeaders.AUTHORIZATION, AuthHeaders.basicAuth(clientId, clientSecret))
                .body(form)
                .retrieve()
                .body(OAuthTokenDto.class);

        if (isNull(response) || isNull(response.accessToken()) || response.accessToken().isBlank()) {
            throw new IllegalStateException("XSUAA token response has no access_token");
        }

        return response.accessToken();
    }
}
