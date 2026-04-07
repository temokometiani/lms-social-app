package com.example.lms.config.security;

import com.example.lms.config.security.order.SecurityOrder;
import com.example.lms.config.security.paths.SecurityPaths;
import com.example.lms.enums.Role;
import com.example.lms.tenant.filter.TenantContextFilter;
import com.example.lms.util.text.CommonConstants;
import com.example.lms.util.text.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import java.util.Collection;
import java.util.Collections;

@Configuration
@Profile("cloud")
public class CloudSecurityConfig {

    private static final RequestMatcher ACTUATOR_MATCHER =
            new AntPathRequestMatcher(SecurityPaths.ACTUATOR_ALL);

    private static final RequestMatcher CALLBACK_MATCHER =
            new AntPathRequestMatcher(SecurityPaths.CALLBACK_ALL);

    private static final RequestMatcher ACTUATOR_OR_CALLBACK_MATCHER =
            new OrRequestMatcher(ACTUATOR_MATCHER, CALLBACK_MATCHER);

    private final TenantContextFilter tenantContextFilter;

    public CloudSecurityConfig(TenantContextFilter tenantContextFilter) {
        this.tenantContextFilter = tenantContextFilter;
    }

    @Bean
    @Order(SecurityOrder.DEFAULT)
    SecurityFilterChain callbackSecurityFilterChain(HttpSecurity http) throws Exception {
        return http
                .securityMatcher(CALLBACK_MATCHER)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .build();
    }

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
                .securityMatcher(new NegatedRequestMatcher(ACTUATOR_OR_CALLBACK_MATCHER))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityPaths.APPLICATION_INFO).permitAll()
                        .anyRequest().hasAnyAuthority(Role.USER.name(), Role.MANAGER.name(), Role.ADMIN.name())
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .addFilterAfter(tenantContextFilter, BearerTokenAuthenticationFilter.class)
                .build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Object authoritiesObj = jwt.getClaims().get(SecurityConstants .AUTHORITIES);

            if (!(authoritiesObj instanceof Collection<?> authorities)) {
                return Collections.emptyList();
            }

            return authorities.stream()
                    .map(Object::toString)
                    .map(a -> a.substring(a.lastIndexOf(CommonConstants.POINT) + 1))
                    .map(SimpleGrantedAuthority::new)
                    .map(GrantedAuthority.class::cast)
                    .toList();
        });

        return authenticationConverter;
    }
}