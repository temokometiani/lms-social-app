package com.example.lms.btp.smtp.destination.dto;

import com.example.lms.btp.smtp.destination.SmtpDestinationProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;


@JsonIgnoreProperties(ignoreUnknown = true)
public record DestinationDto(
        DestinationConfiguration destinationConfiguration,
        SmtpDestinationProperties additionalProperties
) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DestinationConfiguration(
            SmtpDestinationProperties additionalProperties
    ) {}

    public SmtpDestinationProperties smtpProps() {
        if (destinationConfiguration != null && destinationConfiguration.additionalProperties() != null) {
            return destinationConfiguration.additionalProperties();
        }
        return additionalProperties;
    }
}

