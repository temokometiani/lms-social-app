package com.example.lms.applicationinfo.config.security;

import com.example.lms.applicationinfo.config.security.properties.XsuaaProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(XsuaaProperties.class)
public class XsuaaConfig {
}