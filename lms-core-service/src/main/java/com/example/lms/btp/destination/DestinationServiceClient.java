//package com.example.lms.btp.destination;
//
//import com.example.lms.btp.destination.dto.DestinationCreateRequest;
//import com.example.lms.btp.destination.dto.DestinationDto;
//import com.example.lms.util.text.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Profile;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Component;
//import org.springframework.web.client.HttpClientErrorException;
//import org.springframework.web.client.RestClient;
//import org.springframework.web.util.UriComponentsBuilder;
//import org.springframework.web.util.UriUtils;
//
//import java.net.URI;
//import java.nio.charset.StandardCharsets;
//
//@Component
//@Profile("cloud")
//@RequiredArgsConstructor
//public class DestinationServiceClient {
//
//    private final RestClient restClient;
//
//    public DestinationDto getDestination(
//            String destinationBaseUri,
//            String bearerToken,
//            String destinationName
//    ) {
//        URI uri = destinationByNameUri(destinationBaseUri, destinationName);
//
//        try {
//            return restClient.get()
//                    .uri(uri)
//                    .header(HttpHeaders.AUTHORIZATION, HttpConstants .BEARER_PREFIX + bearerToken)
//                    .retrieve()
//                    .body(DestinationDto.class);
//        } catch (HttpClientErrorException.NotFound ex) {
//            throw new DestinationNotFoundException(
//                    DestinationConstants.DESTINATION_NOT_FOUND + destinationName,
//                    ex
//            );
//        }
//    }
//
//    public void createDestination(
//            String destinationBaseUri,
//            String bearerToken,
//            DestinationCreateRequest request
//    ) {
//        URI uri = UriComponentsBuilder
//                .fromUriString(destinationBaseUri)
//                .pathSegment(
//                        DestinationConstants .DESTINATION_CONFIGURATION_SEGMENT,
//                        DestinationConstants .API_VERSION_V1_SEGMENT,
//                        DestinationConstants .SUBACCOUNT_DESTINATIONS_SEGMENT
//                )
//                .build(true)
//                .toUri();
//
//        restClient.post()
//                .uri(uri)
//                .header(HttpHeaders.AUTHORIZATION, HttpConstants .BEARER_PREFIX + bearerToken)
//                .contentType(MediaType.APPLICATION_JSON)
//                .body(request)
//                .retrieve()
//                .toBodilessEntity();
//    }
//
//    public void deleteDestination(
//            String destinationBaseUri,
//            String bearerToken,
//            String destinationName
//    ) {
//        URI uri = destinationByNameUri(destinationBaseUri, destinationName);
//
//        restClient.delete()
//                .uri(uri)
//                .header(HttpHeaders.AUTHORIZATION, HttpConstants .BEARER_PREFIX + bearerToken)
//                .retrieve()
//                .toBodilessEntity();
//    }
//
//    private URI destinationByNameUri(String destinationBaseUri, String destinationName) {
//        String encodedDestinationName =
//                UriUtils.encodePathSegment(destinationName, StandardCharsets.UTF_8);
//
//        return UriComponentsBuilder
//                .fromUriString(destinationBaseUri)
//                .pathSegment(
//                        DestinationConstants .DESTINATION_CONFIGURATION_SEGMENT,
//                        DestinationConstants .API_VERSION_V1_SEGMENT,
//                        DestinationConstants .SUBACCOUNT_DESTINATIONS_SEGMENT,
//                        encodedDestinationName
//                )
//                .build(true)
//                .toUri();
//    }
//}