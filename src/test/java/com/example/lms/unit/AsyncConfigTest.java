package com.example.lms.unit;

import com.example.lms.config.AsyncConfig;
import com.example.lms.config.properties.AsyncProperties;
import org.junit.jupiter.api.Test;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;

class AsyncConfigTest {

    @Test
    void mailExecutor_hasConfiguredProperties() {
        AsyncProperties props = new AsyncProperties();
        props.setCorePoolSize(2);
        props.setMaxPoolSize(4);
        props.setQueueCapacity(100);
        props.setThreadNamePrefix("mail-");

        AsyncConfig config = new AsyncConfig(props);

        Executor executor = config.mailExecutor();
        assertThat(executor).isInstanceOf(ThreadPoolTaskExecutor.class);

        ThreadPoolTaskExecutor tp = (ThreadPoolTaskExecutor) executor;

        assertThat(tp.getCorePoolSize()).isEqualTo(2);
        assertThat(tp.getMaxPoolSize()).isEqualTo(4);
        assertThat(tp.getThreadNamePrefix()).isEqualTo("mail-");
    }
}