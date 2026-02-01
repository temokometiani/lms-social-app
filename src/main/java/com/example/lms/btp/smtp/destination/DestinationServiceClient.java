package com.example.lms.btp.smtp.destination;

import com.example.lms.btp.smtp.dto.response.DestinationResponse;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Component
@Profile("cloud")
public class DestinationServiceClient {

    private final RestClient restClient;

    public DestinationServiceClient(RestClient restClient) {
        this.restClient = Objects.requireNonNull(restClient);
    }

    public DestinationResponse getDestination(String destinationBaseUri, String bearerToken, String destinationName) {
        String base = normalizeBase(destinationBaseUri);
        String encodedName = UriUtils.encodePathSegment(destinationName, StandardCharsets.UTF_8);

        String url = base + "/destination-configuration/v1/destinations/" + encodedName;

        return restClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + bearerToken)
                .retrieve()
                .body(DestinationResponse.class);
    }

    private static String normalizeBase(String base) {
        if (base.endsWith("/")) return base.substring(0, base.length() - 1);
        return base;
    }
}
