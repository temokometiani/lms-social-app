package com.example.lms.unit;

import com.example.lms.enums.Role;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RoleEnumTest {

    @Test
    void enumValues_areStable() {
        assertThat(Role.values()).containsExactly(Role.USER, Role.MANAGER);
        assertThat(Role.valueOf("USER")).isEqualTo(Role.USER);
        assertThat(Role.valueOf("MANAGER")).isEqualTo(Role.MANAGER);
    }
}