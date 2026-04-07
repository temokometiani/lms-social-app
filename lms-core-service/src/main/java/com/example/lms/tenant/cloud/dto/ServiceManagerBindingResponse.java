package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ServiceManagerBindingResponse(
        String id,
        String name,
        Map<String, Object> credentials
) {
}