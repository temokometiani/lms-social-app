package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.dto.response.DestinationResponse;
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

    public DestinationResponse getDestination(String destinationBaseUri,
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
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .retrieve()
                .body(DestinationResponse.class);
    }
}
