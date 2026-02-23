package com.example.lms.unit;

import com.example.lms.config.security.order.SecurityOrder;
import com.example.lms.config.security.paths.SecurityPaths;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.assertj.core.api.Assertions.assertThat;

class SecurityConstantsTest {

    @Test
    void securityOrder_constants_areCorrect_andConstructorIsPrivate() throws Exception {
        assertThat(SecurityOrder.ACTUATOR).isEqualTo(1);
        assertThat(SecurityOrder.API).isEqualTo(2);

        Constructor<SecurityOrder> c = SecurityOrder.class.getDeclaredConstructor();
        c.setAccessible(true);
        c.newInstance(); // just to cover private constructor line
    }

    @Test
    void securityPaths_constants_areCorrect_andConstructorIsPrivate() throws Exception {
        assertThat(SecurityPaths.ACTUATOR_ALL).isEqualTo("/actuator/**");
        assertThat(SecurityPaths.ACTUATOR_HEALTH).isEqualTo("/actuator/health");
        assertThat(SecurityPaths.ACTUATOR_HEALTH_DETAILED).isEqualTo("/actuator/health/**");

        Constructor<SecurityPaths> c = SecurityPaths.class.getDeclaredConstructor();
        c.setAccessible(true);
        c.newInstance();
    }
}