package com.example.lms.tenant.cloud.db.hibernate.config;

import com.example.lms.tenant.cloud.db.hibernate.properties.MultiTenancyProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("cloud")
@EnableConfigurationProperties(MultiTenancyProperties.class)
public class MultiTenancyConfig {
}