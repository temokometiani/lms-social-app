package com.example.lms.featureflags;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

public class FeatureFlagsClient {

    private final RestClient restClient;

    public FeatureFlagsClient(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient);
    }

    public String getRaw(String baseUri, String path, String username, String password) {
        String url = normalizeBase(baseUri) + path;

        String basic = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));

        return restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Basic " + basic)
                .accept(MediaType.APPLICATION_JSON)
                .retrieve()
                .body(String.class);
    }

    private static String normalizeBase(String base) {
        if (base.endsWith("/")) return base.substring(0, base.length() - 1);
        return base;
    }
}
