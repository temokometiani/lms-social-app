package com.example.lms.featureflags;

import java.net.URI;

public record FeatureFlagsBindingCredentials(
        URI uri,
        String username,
        String password
) {}
