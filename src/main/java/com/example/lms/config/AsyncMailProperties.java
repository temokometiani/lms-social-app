package com.example.lms.config;


import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.async.mail")
public class AsyncMailProperties {

    private int corePoolSize ;

    private int maxPoolSize ;

    private int queueCapacity ;

    private String threadNamePrefix ;
}
