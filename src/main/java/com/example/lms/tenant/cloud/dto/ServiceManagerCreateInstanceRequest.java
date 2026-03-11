package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ServiceManagerCreateInstanceRequest(
        String name,
        String service_plan_id,
        String space_guid,
        Map<String, Object> parameters
) {
}