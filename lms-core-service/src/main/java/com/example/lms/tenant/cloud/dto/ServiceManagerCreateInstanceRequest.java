package com.example.lms.tenant.cloud.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ServiceManagerCreateInstanceRequest(
        String tenantId,

        String name,

        @JsonProperty("service_plan_id")
        String servicePlanId,

        @JsonProperty("space_guid")
        String spaceGuid,

        Map<String, Object> parameters
) {
}