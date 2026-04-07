package com.example.lms.saas.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import static java.util.Objects.isNull;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SaasSubscriptionRequest(
        String subscribedSubdomain,
        String subdomain
) {
    public String tenantSubdomain() {
        String string = (!isNull(subscribedSubdomain)  && !subscribedSubdomain.isBlank())
                ? subscribedSubdomain
                : subdomain;

        return (isNull(string)) ? null : string.trim();
    }
}