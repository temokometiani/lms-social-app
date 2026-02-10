package com.example.lms.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@Profile("local")
public class LocalSecurityConfig {

    private static final String ACTUATOR_ALL = "/actuator/**";
    private static final String[] ACTUATOR_HEALTH = {"/actuator/health", "/actuator/health/**"};
    private static final String ROLE_MANAGER = "MANAGER";

    @Bean
    SecurityFilterChain localSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(ACTUATOR_HEALTH).permitAll()
                        .requestMatchers(ACTUATOR_ALL).hasRole(ROLE_MANAGER)
                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}
