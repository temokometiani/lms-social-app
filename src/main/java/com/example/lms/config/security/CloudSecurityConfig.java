package com.example.lms.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@Profile("cloud")
public class CloudSecurityConfig {

    private static final String ACTUATOR_ALL = "/actuator/**";
    private static final String[] ACTUATOR_HEALTH = {"/actuator/health", "/actuator/health/**"};
    private static final String ROLE_MANAGER = "MANAGER";

    @Bean
    @Order(1)
    SecurityFilterChain cloudActuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(ACTUATOR_ALL)
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(ACTUATOR_HEALTH).permitAll()
                        .anyRequest().hasRole(ROLE_MANAGER)
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain cloudApiSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher("/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}


