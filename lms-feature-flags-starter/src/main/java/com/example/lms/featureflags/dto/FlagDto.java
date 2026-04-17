package com.example.lms.featureflags.dto;

public record FlagDto(
        Integer httpStatus,
        String featureName,
        String type,
        String variation
) {}