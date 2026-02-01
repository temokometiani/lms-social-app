package com.example.lms.btp.featureflags;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;

@Component
public class FeatureFlagsClient {

    private final RestClient restClient;

    public FeatureFlagsClient(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient);
    }

    public ResponseEntity<String> getRawResponse(FeatureFlagsProperties p, String path) {
        String base = stripTrailingSlash(p.uri().toString());
        String url = base + ensureLeadingSlash(path);

        return restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, basicAuth(p.username(), p.password()))
                .retrieve()
                .toEntity(String.class);
    }

    public static String encodeKey(String key) {
        return UriUtils.encodePathSegment(key, StandardCharsets.UTF_8);
    }

    private static String basicAuth(String username, String password) {
        String token = Base64.getEncoder()
                .encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
        return "Basic " + token;
    }

    private static String stripTrailingSlash(String s) {
        return s.endsWith("/") ? s.substring(0, s.length() - 1) : s;
    }

    private static String ensureLeadingSlash(String s) {
        return s.startsWith("/") ? s : "/" + s;
    }
}
