package com.example.lms.config.security;

import com.example.lms.config.security.order.SecurityOrder;
import com.example.lms.config.security.paths.SecurityPaths;
import com.example.lms.enums.Role;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
@Profile("cloud")
public class CloudSecurityConfig {

    private static final RequestMatcher ACTUATOR_MATCHER =
            new AntPathRequestMatcher(SecurityPaths.ACTUATOR_ALL);

    @Bean
    @Order(SecurityOrder.ACTUATOR)
    SecurityFilterChain cloudActuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(ACTUATOR_MATCHER)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityPaths.ACTUATOR_HEALTH, SecurityPaths.ACTUATOR_HEALTH_DETAILED).permitAll()
                        .anyRequest().hasAuthority(Role.MANAGER.name())
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

    @Bean
    @Order(SecurityOrder.API)
    SecurityFilterChain cloudApiSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(new NegatedRequestMatcher(ACTUATOR_MATCHER))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().hasAnyAuthority(Role.USER.name(), Role.MANAGER.name())
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

    /**
     * Spring to read XSUAA "authorities" claim.
     * uses values exactly as in JWT.
     */

    private static final String AUTHORITIES="authorities";

    @Bean
    @Order(SecurityOrder.API)
    private JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter converter = new JwtGrantedAuthoritiesConverter();
        converter.setAuthoritiesClaimName(AUTHORITIES);
        converter.setAuthorityPrefix("");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(converter);

        return authenticationConverter;
    }
}
