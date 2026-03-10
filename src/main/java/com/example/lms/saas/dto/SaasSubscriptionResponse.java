package com.example.lms.saas.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class SaasSubscriptionResponse {
    private final String subscriptionUrl;

    public static SaasSubscriptionResponse of(String url) {
        return SaasSubscriptionResponse.builder()
                .subscriptionUrl(url)
                .build();
    }
}
