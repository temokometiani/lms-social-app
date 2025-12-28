package com.example.lms.config;


import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI lmsOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Learning Management System API")
                        .version("1.0.0")
                        .description("Stage 1 - Spring Basics")
                        .contact(new Contact().name("LMS Team")));
    }
}