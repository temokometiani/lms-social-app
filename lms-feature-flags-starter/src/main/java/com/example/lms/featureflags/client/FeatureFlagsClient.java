package com.example.lms.featureflags.client;

import com.example.lms.featureflags.config.FeatureFlagsProperties;
import com.example.lms.featureflags.dto.FlagDto;
import com.example.lms.featureflags.support.AuthUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@RequiredArgsConstructor
public class FeatureFlagsClient {

    private final RestClient restClient;
    private final FeatureFlagsProperties properties;

    public ResponseEntity<FlagDto> getByKey(String key) {
        String encodedKey = UriUtils.encodePathSegment(key, StandardCharsets.UTF_8);
        String url = properties.getEvaluatePath().formatted(properties.getUri(), encodedKey);

        return restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION,
                        AuthUtils.basicAuth(properties.getUsername(), properties.getPassword()))
                .retrieve()
                .toEntity(FlagDto.class);
    }
}