package com.example.lms.featureflags;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.client.RestClient;

@Configuration
@Profile("cloud")
public class FeatureFlagsConfig {

//    @Bean
//    public RestClient restClient(RestClient.Builder builder) {
//        return builder.build();
//    }

    @Bean
    public VcapServicesFeatureFlagsBindingReader vcapServicesFeatureFlagsBindingReader(ObjectMapper om) {
        return new VcapServicesFeatureFlagsBindingReader(om);
    }

    @Bean
    public FeatureFlagsClient featureFlagsClient(RestClient restClient) {
        return new FeatureFlagsClient(restClient);
    }

    @Bean
    public FeatureFlagService featureFlagService(
            VcapServicesFeatureFlagsBindingReader reader,
            FeatureFlagsClient client,
            ObjectMapper om,
            @Value("${app.smtp.feature-flags-path:/api/v2/evaluate/{key}}") String pathTemplate
    ) {
        return new RemoteFeatureFlagService(reader, client, om, pathTemplate);
    }
}

