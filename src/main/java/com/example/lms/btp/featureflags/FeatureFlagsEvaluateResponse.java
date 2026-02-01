package com.example.lms.btp.featureflags;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record FeatureFlagsEvaluateResponse(String variation) {}
