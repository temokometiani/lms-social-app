package com.example.lms.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;


@Getter
@Setter
@ConfigurationProperties(prefix = "app.security")
public class LocalUsersProperties {

    private List<Credentials> users;

    @Getter
    @Setter
    public static class Credentials {
        private String username;
        private String password;
        private String roles;
    }
}
