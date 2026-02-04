package com.example.lms.btp.smtp.dto.response;

import com.example.lms.btp.smtp.destination.SmtpDestinationProperties;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DestinationResponse(
        DestinationConfiguration destinationConfiguration,
        Map<String, Object> additionalProperties
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DestinationConfiguration(
            Map<String, Object> additionalProperties
    ) {}

    private Map<String, Object> rawSmtpProps() {
        if (destinationConfiguration != null && destinationConfiguration.additionalProperties() != null) {
            return destinationConfiguration.additionalProperties();
        }
        return additionalProperties;
    }

    public SmtpDestinationProperties smtpProps(ObjectMapper mapper) {
        Map<String, Object> props = rawSmtpProps();
        if (props == null) {
            return null;
        }
        return mapper.convertValue(props, SmtpDestinationProperties.class);
    }
}
