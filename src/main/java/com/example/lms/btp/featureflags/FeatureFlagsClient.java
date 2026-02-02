package com.example.lms.btp.featureflags;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class FeatureFlagsClient {

    private static final String BASIC_PREFIX = "Basic ";
    private static final String CREDENTIALS_SEPARATOR = ":";

    private final RestClient restClient;

    @Value("${app.smtp.feature-flags-path:%s/api/v2/evaluate/%s}")
    private String urlTemplate;

    public ResponseEntity<FlagDto> getByName(FeatureFlagsProperties properties, String key) {
        String encodedKey = encodeKey(key);
        String url = urlTemplate.formatted(properties.uri().toString(), encodedKey);

        return restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, basicAuth(properties.username(), properties.password()))
                .retrieve()
                .toEntity(FlagDto.class);
    }

    public static String encodeKey(String key) {
        return UriUtils.encodePathSegment(key, StandardCharsets.UTF_8);
    }

    private static String basicAuth(String username, String password) {
        String token = Base64.getEncoder()
                .encodeToString((username + CREDENTIALS_SEPARATOR + password).getBytes(StandardCharsets.UTF_8));
        return BASIC_PREFIX + token;
    }
}
