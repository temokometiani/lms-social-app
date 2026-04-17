//package com.example.lms.btp.featureflags;
//
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.context.annotation.Profile;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.HttpStatusCode;
//import org.springframework.http.ResponseEntity;
//import org.springframework.retry.annotation.Backoff;
//import org.springframework.retry.annotation.Recover;
//import org.springframework.retry.annotation.Retryable;
//import org.springframework.stereotype.Service;
//import org.springframework.web.client.HttpServerErrorException;
//import org.springframework.web.client.ResourceAccessException;
//
//import java.util.Optional;
//
//@Slf4j
//@Service
//@Profile("cloud")
//@RequiredArgsConstructor
//public class CloudFeatureFlagsService implements FeatureFlagsService {
//
//    private final FeatureFlagsProperties properties;
//    private final FeatureFlagsClient client;
//
//    @Retryable(
//            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
//            backoff = @Backoff(delay = 300, multiplier = 2.0)
//    )
//    @Override
//    public boolean isEnabled(String key) {
//        ResponseEntity<FlagDto> response = client.getByKey(properties, key);
//        HttpStatusCode status = response.getStatusCode();
//
//        if (status.value() == HttpStatus.OK.value()) {
//            return true;
//        } else if (status.value() == HttpStatus.NO_CONTENT.value()) {
//            return false;
//        } else {
//
//            return Optional.ofNullable(response.getBody())
//                    .map(FlagDto::variation)
//                    .map(Boolean::parseBoolean)
//                    .orElseThrow(() -> new IllegalStateException(
//                            "Unexpected status=%s with empty body for key=%s".formatted(status, key)
//                    ));
//        }
//
//    }
//
//    @Recover
//    public boolean recover(Exception ex, String key) {
//        log.error("Feature Flags failed after retries for key={}, defaulting to OFF", key, ex);
//        return false;
//    }
//}
