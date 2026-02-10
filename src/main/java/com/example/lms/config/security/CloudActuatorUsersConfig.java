package com.example.lms.config.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@Profile("cloud")
public class CloudActuatorUsersConfig {

    private static final String ROLE_MANAGER = "MANAGER";


    @Bean
    public InMemoryUserDetailsManager actuatorUsers(PasswordEncoder encoder) {
        UserDetails manager = User.builder()
                .username("manager")
                .password(encoder.encode("manager123"))
                .roles(ROLE_MANAGER)
                .build();

        return new InMemoryUserDetailsManager(manager);
    }
}
