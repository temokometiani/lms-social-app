package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ServiceManagerTokenResponse(

        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("token_type")
        String tokenType,

        @JsonProperty("expires_in")
        Long expiresIn
) {
}