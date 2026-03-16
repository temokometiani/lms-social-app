package com.example.lms.btp.destination;

import com.example.lms.btp.destination.dto.DestinationDto;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;
import org.springframework.web.util.UriUtils;

import java.net.URI;
import java.nio.charset.StandardCharsets;

@Component
@Profile("cloud")
@RequiredArgsConstructor
public class DestinationServiceClient {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String DESTINATION_CONFIGURATION_SEGMENT = "destination-configuration";
    private static final String API_VERSION_V1_SEGMENT = "v1";
    private static final String DESTINATIONS_SEGMENT = "destinations";

    private final RestClient restClient;

    public DestinationDto getDestination(
            String destinationBaseUri,
            String bearerToken,
            String destinationName
    ) {
        String encodedDestinationName =
                UriUtils.encodePathSegment(destinationName, StandardCharsets.UTF_8);

        URI uri = UriComponentsBuilder
                .fromUriString(destinationBaseUri)
                .pathSegment(
                        DESTINATION_CONFIGURATION_SEGMENT,
                        API_VERSION_V1_SEGMENT,
                        DESTINATIONS_SEGMENT,
                        encodedDestinationName
                )
                .build(true)
                .toUri();

        try {
            return restClient.get()
                    .uri(uri)
                    .header(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + bearerToken)
                    .retrieve()
                    .body(DestinationDto.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DestinationNotFoundException(
                    "Destination not found: " + destinationName,
                    ex
            );
        }
    }
}