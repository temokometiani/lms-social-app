package com.example.lms.config;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.async.mail")
public class AsyncMailProperties {

    //Core thread count kept in the pool even when idle.

    private int corePoolSize ;

    //  Maximum threads allowed during bursts.

    private int maxPoolSize ;

    //Queue capacity before new threads are created (and before reject policy triggers).

    private int queueCapacity ;

    // Thread name prefix for easier debugging in logs
    private String threadNamePrefix ;
}
