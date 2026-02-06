package com.example.lms.btp.destination;

import com.example.lms.btp.destination.dto.DestinationConfigurationDto;
import com.example.lms.btp.destination.dto.DestinationDto;
import com.example.lms.btp.smtp.SmtpCredentials;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import static java.util.Objects.isNull;

@Slf4j
@Service
@Profile("cloud")
@RequiredArgsConstructor
public class DestinationSmtpApiClient {

    private final DestinationServiceProperties properties;
    private final OAuthTokenClient oAuthTokenClient;
    private final DestinationServiceClient destinationServiceClient;

    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            backoff = @Backoff(delay = 500, multiplier = 2.0)
    )
    public SmtpCredentials getByName(String destinationName) {
        log.debug("Fetching SMTP credentials from Destination '{}'", destinationName);

        String token = oAuthTokenClient.getToken(
                properties.tokenUrl(),
                properties.clientId(),
                properties.clientSecret()
        );

        DestinationDto destination = destinationServiceClient.getDestination(
                properties.uri(),
                token,
                destinationName
        );

        if (isNull(destination)) {
            throw new IllegalStateException("Destination '%s' returned null response.".formatted(destinationName));
        }

        DestinationConfigurationDto cfg = destination.getDestinationConfiguration();
        if (cfg == null) {
            throw new IllegalStateException("Destination '%s' has no destinationConfiguration.".formatted(destinationName));
        }

        return new SmtpCredentials(
                requireNonBlank(cfg.getHost(), "mail.host", destinationName),
                requirePort(cfg.getPort(), "mail.port", destinationName),
                requireNonBlank(cfg.getUsername(), "mail.username", destinationName),
                requireNonBlank(cfg.getPassword(), "mail.password", destinationName),
                requireNonBlank(cfg.getFrom(), "mail.from", destinationName)
        );
    }

    @Recover
    public SmtpCredentials recover(Exception ex, String destinationName) {
        log.error("Destination SMTP fetch failed after retries for destination={}", destinationName, ex);
        throw new IllegalStateException(
                "Cannot fetch SMTP credentials from Destination after retries: %s".formatted(destinationName),
                ex
        );
    }

    private String requireNonBlank(String value, String key, String destinationName) {
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Destination '%s' missing/blank key: %s".formatted(destinationName, key));
        }
        return value.trim();
    }

    private int requirePort(Integer value, String key, String destinationName) {
        if (value == null || value <= 0) {
            throw new IllegalStateException("Destination '%s' missing/invalid key: %s".formatted(destinationName, key));
        }
        return value;
    }
}
