package com.example.lms.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties(prefix = "app.async.mail")
public class AsyncMailProperties {

    /**
     * Core thread count kept in the pool even when idle.
     */
    private int corePoolSize = 4;

    /**
     * Maximum threads allowed during bursts.
     */
    private int maxPoolSize = 8;

    /**
     * Queue capacity before new threads are created (and before reject policy triggers).
     */
    private int queueCapacity = 200;

    /**
     * Thread name prefix for easier debugging in logs.
     */
    private String threadNamePrefix = "mail-";
}
