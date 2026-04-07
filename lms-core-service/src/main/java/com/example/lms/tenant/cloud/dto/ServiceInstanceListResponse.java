package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ServiceInstanceListResponse(
        List<ServiceManagerResourceResponse> items, @JsonProperty("num_items") int numItems) {}