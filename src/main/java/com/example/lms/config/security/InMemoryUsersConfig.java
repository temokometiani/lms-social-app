package com.example.lms.config.security;

import com.example.lms.config.properties.LocalUsersProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

import java.util.Arrays;
import java.util.List;

@Configuration
@Profile("local")
@EnableConfigurationProperties(LocalUsersProperties.class)
@RequiredArgsConstructor
public class InMemoryUsersConfig {

    private final LocalUsersProperties props;

    @Bean
    @ConditionalOnMissingBean(UserDetailsService.class)
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {

        List<UserDetails> userDetails = props.getUsers().stream()
                .map(u -> User.builder()
                        .username(u.getUsername())
                        .password(encoder.encode(u.getPassword()))
                        .roles(parseRoles(u.getRoles()))
                        .build()
                )
                .toList();

        return new InMemoryUserDetailsManager(userDetails);
    }

    private String[] parseRoles(String roles) {
        if (roles == null || roles.isBlank()) {
            return new String[0];
        }
        return Arrays.stream(roles.split(","))
                .map(String::trim)
                .filter(s -> !s.isBlank())
                .toArray(String[]::new);
    }
}
