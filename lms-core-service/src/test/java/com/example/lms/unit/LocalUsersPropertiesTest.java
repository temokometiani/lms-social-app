package com.example.lms.unit;

import com.example.lms.config.properties.LocalUsersProperties;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class LocalUsersPropertiesTest {

    @Test
    void properties_storeUsersAndCredentials() {
        LocalUsersProperties.Credentials c1 = new LocalUsersProperties.Credentials();
        c1.setUsername("admin");
        c1.setPassword("secret");
        c1.setRoles("ADMIN,MANAGER");

        LocalUsersProperties props = new LocalUsersProperties();
        props.setUsers(List.of(c1));

        assertThat(props.getUsers()).hasSize(1);
        assertThat(props.getUsers().get(0).getUsername()).isEqualTo("admin");
        assertThat(props.getUsers().get(0).getPassword()).isEqualTo("secret");
        assertThat(props.getUsers().get(0).getRoles()).isEqualTo("ADMIN,MANAGER");
    }
}