package com.example.lms.btp.smtp.destination;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Profile;
import org.springframework.validation.annotation.Validated;

import java.net.URI;

@Validated
@Profile("cloud")
@ConfigurationProperties(prefix = "btp.services.destination-service")
public record DestinationServiceProperties(
        @NotBlank
        String clientId,

        @NotBlank
        String clientSecret,

        @NotNull
        URI uri,

        @NotNull
        URI tokenUrl
) {}