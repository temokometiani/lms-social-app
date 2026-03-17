package com.example.lms.btp.destination;

import com.example.lms.btp.destination.dto.DestinationDto;
import com.example.lms.util.text.Text;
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
                        Text.DESTINATION_CONFIGURATION_SEGMENT,
                        Text.API_VERSION_V1_SEGMENT,
                        Text.DESTINATIONS_SEGMENT,
                        encodedDestinationName
                )
                .build(true)
                .toUri();

        try {
            return restClient.get()
                    .uri(uri)
                    .header(HttpHeaders.AUTHORIZATION, Text.BEARER_PREFIX + bearerToken)
                    .retrieve()
                    .body(DestinationDto.class);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new DestinationNotFoundException(
                    Text.DESTINATION_NOT_FOUND + destinationName,
                    ex
            );
        }
    }
}