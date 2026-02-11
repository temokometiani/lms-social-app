package com.example.lms.config.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.security.users")
public class LocalUsersProperties {

    private Credentials manager;
    private Credentials user;

    @Getter
    @Setter
    public static class Credentials {
        private String username;
        private String password;
    }
}
