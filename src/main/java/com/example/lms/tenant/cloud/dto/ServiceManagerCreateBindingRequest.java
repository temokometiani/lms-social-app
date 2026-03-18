package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ServiceManagerCreateBindingRequest(
        String name,

        @JsonProperty("service_instance_id")
        String service_instance_id,

        Map<String, Object> parameters
) {
}