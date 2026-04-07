package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ServiceManagerResourceResponse(
        String id,
        String name,
        String type,
        boolean ready,
        boolean usable
) {
}