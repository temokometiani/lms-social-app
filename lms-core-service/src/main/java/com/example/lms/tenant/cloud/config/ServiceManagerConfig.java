package com.example.lms.tenant.cloud.config;

import com.example.lms.tenant.cloud.config.properties.ServiceManagerProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ServiceManagerProperties.class)
public class ServiceManagerConfig {
}