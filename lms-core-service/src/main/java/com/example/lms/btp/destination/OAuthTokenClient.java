//package com.example.lms.btp.destination;
//
//import com.example.lms.btp.destination.dto.OAuthTokenDto;
//import com.example.lms.btp.util.AuthUtils;
//import com.example.lms.util.text.*;
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Profile;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.MediaType;
//import org.springframework.stereotype.Component;
//import org.springframework.util.LinkedMultiValueMap;
//import org.springframework.util.MultiValueMap;
//import org.springframework.web.client.RestClient;
//import org.springframework.web.util.UriComponentsBuilder;
//
//import static java.util.Objects.isNull;
//
//@Component
//@Profile("cloud")
//@RequiredArgsConstructor
//public class OAuthTokenClient {
//
//    private final RestClient restClient;
//    private final CurrentJwtTokenService currentJwtTokenService;
//
//    public String getProviderToken(String url, String clientId, String clientSecret) {
//        String tokenUrl = UriComponentsBuilder
//                .fromUriString(url)
//                .path(HttpConstants .OAUTH_TOKEN_PATH)
//                .build(true)
//                .toUriString();
//
//        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
//        form.add(ServiceManagerConstants.GRANT_TYPE, ServiceManagerConstants.CLIENT_CREDENTIALS);
//
//        OAuthTokenDto response = restClient.post()
//                .uri(tokenUrl)
//                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
//                .header(HttpHeaders.AUTHORIZATION, AuthUtils.basicAuth(clientId, clientSecret))
//                .body(form)
//                .retrieve()
//                .body(OAuthTokenDto.class);
//
//        if (isNull(response)) {
//            throw new IllegalStateException(DestinationConstants .XSUAA_TOKEN_RESPONSE_IS_NULL);
//        }
//
//        if (isNull(response.accessToken())) {
//            throw new IllegalStateException(DestinationConstants .XSUAA_TOKEN_RESPOSE_HAS_NO_ACCESS_TOKEN);
//        }
//
//        if (response.accessToken().isBlank()) {
//            throw new IllegalStateException(DestinationConstants .XSUAA_TOKEN_RESPONSE_HAS_BLANK_ACCESS_TOKEN);
//        }
//
//        return response.accessToken();
//    }
//
//    public String getSubscriberToken() {
//        return currentJwtTokenService.getRequiredTokenValue();
//    }
//}