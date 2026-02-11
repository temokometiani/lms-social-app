package com.example.lms.config.security;

import com.example.lms.config.security.order.SecurityOrder;
import com.example.lms.config.security.paths.SecurityPaths;
import com.example.lms.enums.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@Profile("cloud")
public class CloudSecurityConfig {

    @Bean
    @Order(SecurityOrder.ACTUATOR)
    SecurityFilterChain cloudActuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(SecurityPaths.ACTUATOR_ALL)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityPaths.ACTUATOR_HEALTH, SecurityPaths.ACTUATOR_HEALTH_DETAILED).permitAll()
                        .anyRequest().hasRole(Role.MANAGER.name())
                )
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    @Order(SecurityOrder.API)
    SecurityFilterChain cloudApiSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                // IMPORTANT: do NOT apply this chain to actuator paths
                .securityMatcher(request -> !request.getRequestURI().startsWith("/actuator"))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
                .build();
    }
}
