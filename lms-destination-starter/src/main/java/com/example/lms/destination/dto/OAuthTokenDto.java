package com.example.lms.destination.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record OAuthTokenDto(
        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("token_type")
        String tokenType,

        @JsonProperty("expires_in")
        Long expiresIn
) {}
