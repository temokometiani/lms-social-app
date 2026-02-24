package com.example.lms.unit;

import com.example.lms.config.properties.CacheProperties;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CachePropertiesRecordTest {

    @Test
    void record_accessors_work() {
        CacheProperties.FeatureFlags ff = new CacheProperties.FeatureFlags(10, 60);
        CacheProperties.SmtpDestination sd = new CacheProperties.SmtpDestination(20, 5);

        CacheProperties props = new CacheProperties(ff, sd);

        assertThat(props.featureFlags().maximumSize()).isEqualTo(10);
        assertThat(props.featureFlags().expireAfterWriteSeconds()).isEqualTo(60);

        assertThat(props.smtpDestination().maximumSize()).isEqualTo(20);
        assertThat(props.smtpDestination().expireAfterWriteMinutes()).isEqualTo(5);
    }
}