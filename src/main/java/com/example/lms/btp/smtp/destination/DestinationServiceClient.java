package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.destination.dto.DestinationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.net.URI;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class DestinationServiceClient {

    private final RestClient restClient;

    private static final String BEARER_PREFIX = "Bearer ";

    public DestinationDto getDestination(String destinationBaseUri,
                                         String bearerToken,
                                         String destinationName) {

        URI uri = UriComponentsBuilder
                .fromUriString(destinationBaseUri)
                .pathSegment(
                        "destination-configuration",
                        "v1",
                        "destinations",
                        UriUtils.encodePathSegment(destinationName, StandardCharsets.UTF_8)
                )
                .build(true)
                .toUri();

        return restClient.get()
                .uri(uri)
                .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + bearerToken)
                .retrieve()
                .body(DestinationDto.class);
    }
}
