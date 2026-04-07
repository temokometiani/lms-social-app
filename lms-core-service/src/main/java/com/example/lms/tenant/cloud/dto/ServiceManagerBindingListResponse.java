package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ServiceManagerBindingListResponse(
        List<ServiceManagerBindingResponse> items
) {}