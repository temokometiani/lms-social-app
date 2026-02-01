package com.example.lms.btp.smtp.destination;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

import static java.util.Objects.isNull;

@Component
@Profile("cloud")
public class OAuthTokenClient {

    private static final String TOKEN_PATH = "/oauth/token";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OAuthTokenClient(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = Objects.requireNonNull(restClient, "restClient");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    }

    public String getClientCredentialsToken(String xsuaaUrl, String clientId, String clientSecret) {
        String tokenUrl = stripTrailingSlash(xsuaaUrl) + TOKEN_PATH;

        String basic = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        String response = restClient.post()
                .uri(tokenUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                .body(form)
                .retrieve()
                .body(String.class);

        if (isNull(response) || response.isBlank()) {
            throw new IllegalStateException("XSUAA token response is empty");
        }

        return extractAccessToken(response);
    }

    private String extractAccessToken(String rawJson) {
        try {
            JsonNode json = objectMapper.readTree(rawJson);
            JsonNode token = json.get("access_token");
            if (isNull(token) || token.asText().isBlank()) {
                throw new IllegalStateException("XSUAA token response has no access_token");
            }
            return token.asText();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse XSUAA token response: " + e.getMessage(), e);
        }
    }

    private static String stripTrailingSlash(String base) {
        return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }
}
