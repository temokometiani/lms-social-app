package com.example.lms.unit;

import com.example.lms.enums.Role;
import org.junit.jupiter.api.Test;

import static com.example.lms.enums.Role.*;
import static org.assertj.core.api.Assertions.assertThat;

class RoleEnumTest {

    @Test
    void enumValues_areStable() {
        assertThat(Role.values()).containsExactly(USER, MANAGER, ADMIN);
        assertThat(Role.valueOf("USER")).isEqualTo(USER);
        assertThat(Role.valueOf("MANAGER")).isEqualTo(MANAGER);
        assertThat(Role.valueOf("ADMIN")).isEqualTo(ADMIN);
    }
}