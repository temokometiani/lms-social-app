package com.example.lms.applicationinfo.dto;

import lombok.Builder;

@Builder
public record ApplicationInfoResponse(
        String tokenUrl,
        String clientId,
        String clientSecret
) {}