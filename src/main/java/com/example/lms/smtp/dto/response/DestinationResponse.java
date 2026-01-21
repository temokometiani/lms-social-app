package com.example.lms.smtp.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DestinationResponse(
        DestinationConfiguration destinationConfiguration,
        Map<String, Object> additionalProperties ) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DestinationConfiguration(
            Map<String, Object> additionalProperties
    ) {
    }

    public Map<String, Object> smtpProps() {
        if (destinationConfiguration != null && destinationConfiguration.additionalProperties() != null) {
            return destinationConfiguration.additionalProperties();
        }
        return additionalProperties;
    }
}
