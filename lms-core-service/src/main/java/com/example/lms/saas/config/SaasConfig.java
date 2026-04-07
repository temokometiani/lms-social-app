package com.example.lms.saas.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SaasAppRouterProperties.class)
public class SaasConfig {}