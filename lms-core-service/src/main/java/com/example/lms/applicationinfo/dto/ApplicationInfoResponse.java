package com.example.lms.applicationinfo.dto;

public record ApplicationInfoResponse(
        String tokenUrl,
        String clientId,
        String clientSecret
) {}