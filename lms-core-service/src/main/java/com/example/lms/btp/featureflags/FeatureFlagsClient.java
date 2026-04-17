//package com.example.lms.btp.featureflags;
//
//import com.example.lms.btp.util.AuthUtils;
//import lombok.RequiredArgsConstructor;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Component;
//import org.springframework.web.client.RestClient;
//import org.springframework.web.util.UriUtils;
//
//import java.nio.charset.StandardCharsets;
//
//@Component
//@RequiredArgsConstructor
//public class FeatureFlagsClient {
//
//    private final RestClient restClient;
//
//    @Value("${app.smtp.feature-flags-path:%s/api/v2/evaluate/%s}")
//    private String urlTemplate;
//
//    public ResponseEntity<FlagDto> getByKey(FeatureFlagsProperties properties, String key) {
//        String encodedKey = UriUtils.encodePathSegment(key, StandardCharsets.UTF_8);
//        String url = urlTemplate.formatted(properties.uri(), encodedKey);
//
//        return restClient.get()
//                .uri(url)
//                .header(HttpHeaders.AUTHORIZATION, AuthUtils.basicAuth(properties.username(), properties.password()))
//                .retrieve()
//                .toEntity(FlagDto.class);
//    }
//}
