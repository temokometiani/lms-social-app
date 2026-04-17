package com.example.lms.btp.destination;

import com.example.lms.btp.smtp.SmtpCredentials;
import com.example.lms.destination.auth.OAuthTokenClient;
import com.example.lms.destination.client.DestinationServiceClient;
import com.example.lms.destination.config.DestinationServiceProperties;
import com.example.lms.destination.dto.DestinationConfigurationDto;
import com.example.lms.destination.dto.DestinationDto;
import com.example.lms.util.text.MailConstants;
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
    public SmtpCredentials getSubscriberDestinationByName(String destinationName) {
        log.debug("Fetching subscriber SMTP destination '{}'", destinationName);

        String token = oAuthTokenClient.getSubscriberToken();

        DestinationDto destination = destinationServiceClient.getDestination(
                properties.getDestinationServiceUri(),
                token,
                destinationName
        );

        return mapToSmtpCredentials(destination, destinationName);
    }

    @Retryable(
            retryFor = {ResourceAccessException.class, HttpServerErrorException.class},
            backoff = @Backoff(delay = 500, multiplier = 2.0)
    )
    public SmtpCredentials getProviderDestinationByName(String destinationName) {
        log.debug("Fetching provider SMTP destination '{}'", destinationName);

        String token = oAuthTokenClient.getProviderToken(
                properties.getTokenServiceUri(),
                properties.getClientId(),
                properties.getClientSecret()
        );

        DestinationDto destination = destinationServiceClient.getDestination(
                properties.getDestinationServiceUri(),
                token,
                destinationName
        );

        return mapToSmtpCredentials(destination, destinationName);
    }

    @Recover
    public SmtpCredentials recover(Exception ex, String destinationName) {
        log.error("Destination SMTP fetch failed after retries for destination={}", destinationName, ex);
        throw new IllegalStateException(
                "Cannot fetch SMTP credentials from Destination after retries: %s".formatted(destinationName),
                ex
        );
    }

    private SmtpCredentials mapToSmtpCredentials(DestinationDto destination, String destinationName) {
        if (isNull(destination)) {
            throw new IllegalStateException(
                    "Destination '%s' returned null response.".formatted(destinationName)
            );
        }

        DestinationConfigurationDto cfg = destination.getDestinationConfiguration();

        if (isNull(cfg)) {
            throw new IllegalStateException(
                    "Destination '%s' has no destinationConfiguration.".formatted(destinationName)
            );
        }

        return new SmtpCredentials(
                requireNonBlank(cfg.getHost(), MailConstants.MAIL_HOST, destinationName),
                requirePort(cfg.getPort(), MailConstants.MAIL_PORT, destinationName),
                requireNonBlank(cfg.getUsername(), MailConstants.MAIL_USERNAME, destinationName),
                requireNonBlank(cfg.getPassword(), MailConstants.MAIL_PASSWORD, destinationName),
                requireNonBlank(cfg.getFrom(), MailConstants.MAIL_FROM, destinationName)
        );
    }

    private String requireNonBlank(String value, String key, String destinationName) {
        if (isNull(value)) {
            throw new IllegalStateException(
                    "Destination '%s' missing key: %s".formatted(destinationName, key)
            );
        }

        if (value.isBlank()) {
            throw new IllegalStateException(
                    "Destination '%s' blank key: %s".formatted(destinationName, key)
            );
        }

        return value.trim();
    }

    private int requirePort(Integer value, String key, String destinationName) {
        if (isNull(value)) {
            throw new IllegalStateException(
                    "Destination '%s' missing key: %s".formatted(destinationName, key)
            );
        }

        if (value <= 0) {
            throw new IllegalStateException(
                    "Destination '%s' invalid key: %s".formatted(destinationName, key)
            );
        }

        return value;
    }
}