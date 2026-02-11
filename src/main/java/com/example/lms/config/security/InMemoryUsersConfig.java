package com.example.lms.config.security;

import com.example.lms.config.properties.LocalUsersProperties;
import com.example.lms.enums.Role;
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

@Configuration
@Profile("local")
@EnableConfigurationProperties(LocalUsersProperties.class)
@RequiredArgsConstructor
public class InMemoryUsersConfig {

    private final LocalUsersProperties users;

    @Bean
    @ConditionalOnMissingBean(UserDetailsService.class)
    public UserDetailsService userDetailsService(PasswordEncoder encoder) {

        UserDetails manager = User.builder()
                .username(users.getManager().getUsername())
                .password(encoder.encode(users.getManager().getPassword()))
                .roles(Role.MANAGER.name())
                .build();

        UserDetails user = User.builder()
                .username(users.getUser().getUsername())
                .password(encoder.encode(users.getUser().getPassword()))
                .roles(Role.USER.name())
                .build();

        return new InMemoryUserDetailsManager(manager, user);
    }
}
