package com.example.lms.unit;

import com.example.lms.config.properties.LocalUsersProperties;
import com.example.lms.config.security.InMemoryUsersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class InMemoryUsersConfigTest {

    @Test
    void buildsUserDetailsService_andParsesRoles() {
        // given
        LocalUsersProperties props = new LocalUsersProperties();

        LocalUsersProperties.Credentials u1 = new LocalUsersProperties.Credentials();
        u1.setUsername("user");
        u1.setPassword("pass");
        u1.setRoles("USER, MANAGER"); // spaces -> trim

        LocalUsersProperties.Credentials u2 = new LocalUsersProperties.Credentials();
        u2.setUsername("emptyRoles");
        u2.setPassword("pass2");
        u2.setRoles("   "); // blank -> no roles

        props.setUsers(List.of(u1, u2));

        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.encode("pass")).thenReturn("ENC1");
        when(encoder.encode("pass2")).thenReturn("ENC2");

        InMemoryUsersConfig cfg = new InMemoryUsersConfig(props);

        UserDetailsService uds = cfg.userDetailsService(encoder);

        var user = uds.loadUserByUsername("user");
        assertThat(user.getPassword()).isEqualTo("ENC1");
        assertThat(user.getAuthorities())
                .extracting(a -> a.getAuthority())
                .contains("ROLE_USER", "ROLE_MANAGER");

        var emptyRoles = uds.loadUserByUsername("emptyRoles");
        assertThat(emptyRoles.getPassword()).isEqualTo("ENC2");
        assertThat(emptyRoles.getAuthorities()).isEmpty();

        verify(encoder).encode("pass");
        verify(encoder).encode("pass2");
        verifyNoMoreInteractions(encoder);
    }

    @Test
    void parsesNullRoles_toEmptyArray() {
        LocalUsersProperties props = new LocalUsersProperties();

        LocalUsersProperties.Credentials u = new LocalUsersProperties.Credentials();
        u.setUsername("u");
        u.setPassword("p");
        u.setRoles(null);

        props.setUsers(List.of(u));

        PasswordEncoder encoder = mock(PasswordEncoder.class);
        when(encoder.encode("p")).thenReturn("ENC");

        InMemoryUsersConfig cfg = new InMemoryUsersConfig(props);

        UserDetailsService uds = cfg.userDetailsService(encoder);

        var user = uds.loadUserByUsername("u");
        assertThat(user.getAuthorities()).isEmpty();
    }
}