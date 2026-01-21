package com.example.lms.smtp.destination;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

public class OAuthTokenClient {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public OAuthTokenClient(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = Objects.requireNonNull(restClient);
        this.objectMapper = Objects.requireNonNull(objectMapper);
    }

    public String getClientCredentialsToken(String xsuaaUrl, String clientId, String clientSecret) {
        String tokenUrl = normalizeBase(xsuaaUrl) + "/oauth/token";

        String basic = Base64.getEncoder()
                .encodeToString((clientId + ":" + clientSecret).getBytes(StandardCharsets.UTF_8));

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");

        String response = restClient.post()
                .uri(tokenUrl)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                .body(String.class)
                .retrieve()
                .body(String.class);

        if (response == null || response.isBlank()) {
            throw new IllegalStateException("XSUAA token response is empty");
        }

        try {
            JsonNode json = objectMapper.readTree(response);
            JsonNode token = json.get("access_token");
            if (token == null || token.asText().isBlank()) {
                throw new IllegalStateException("XSUAA token response has no access_token");
            }
            return token.asText();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse XSUAA token response: " + e.getMessage(), e);
        }
    }

    private static String normalizeBase(String base) {
        if (base.endsWith("/")) return base.substring(0, base.length() - 1);
        return base;
    }
}
