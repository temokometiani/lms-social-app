package com.example.lms.featureflags;

import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

public class FeatureFlagsClient {

    private final RestClient restClient;

    public FeatureFlagsClient(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient);
    }

    public String getRaw(FeatureFlagsBindingCredentials c, String path) {
        String base = stripTrailingSlash(c.uri().toString());
        String url = base + ensureLeadingSlash(path);

        return restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, basicAuth(c.username(), c.password()))
                .retrieve()
                .body(String.class);
    }

    public static String encodeKey(String key) {
        return org.springframework.web.util.UriUtils.encodePathSegment(key, StandardCharsets.UTF_8);
    }


    private static String basicAuth(String username, String password) {
        String token = Base64.getEncoder().encodeToString((username + ":" + password)
                .getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    private static String stripTrailingSlash(String s) {
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }

    private static String ensureLeadingSlash(String s) {
        return s.startsWith("/") ? s : "/" + s;
    }
}
