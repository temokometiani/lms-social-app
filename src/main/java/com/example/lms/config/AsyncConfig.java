package com.example.lms.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@EnableAsync
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(AsyncMailProperties.class)
public class AsyncConfig {
    public static final String MAIL_EXECUTOR = "mailExecutor";

    private final AsyncMailProperties props;
    /**
     * Dedicated executor for sending emails.
     * Each email will run on a thread from this pool.
     */
    @Bean(name = MAIL_EXECUTOR)
    public Executor mailExecutor(AsyncMailProperties props) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(props.getCorePoolSize());
        executor.setMaxPoolSize(props.getMaxPoolSize());
        executor.setQueueCapacity(props.getQueueCapacity());
        executor.setThreadNamePrefix(props.getThreadNamePrefix());
        executor.initialize();
        return executor;
    }
}
