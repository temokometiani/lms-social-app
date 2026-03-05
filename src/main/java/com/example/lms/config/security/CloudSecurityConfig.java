package com.example.lms.config.security;

import com.example.lms.config.security.order.SecurityOrder;
import com.example.lms.config.security.paths.SecurityPaths;
import com.example.lms.enums.Role;
import com.example.lms.saas.text.Text;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.NegatedRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.stream.Collectors;

@Configuration
@Profile("cloud")
public class CloudSecurityConfig {

    private static final RequestMatcher ACTUATOR_MATCHER =
            new AntPathRequestMatcher(SecurityPaths.ACTUATOR_ALL);

    @Bean
    @Order(0)
    SecurityFilterChain defaultSecurityFilterChain(HttpSecurity http) throws Exception {
        return http.securityMatcher(SecurityPaths.CALLBACK_ALL)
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
                .securityMatcher(new NegatedRequestMatcher(ACTUATOR_MATCHER))
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(SecurityPaths.APPLICATION_INFO).permitAll()
                        .anyRequest().hasAnyAuthority(Role.USER.name(), Role.MANAGER.name(), Role.ADMIN.name())
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
                )
                .build();
    }

    private static final String AUTHORITIES = "authorities";

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter((Converter<Jwt, Collection<GrantedAuthority>>) jwt -> {
            Object authoritiesObj = jwt.getClaims().get(AUTHORITIES);

            if (!(authoritiesObj instanceof Collection<?> authorities)) {
                return java.util.List.of();
            }

            return authorities.stream()
                    .map(Object::toString)
                    .map(a -> a.substring(a.lastIndexOf(Text.POINT) + 1))
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toList());
        });

        return authenticationConverter;
    }
}
