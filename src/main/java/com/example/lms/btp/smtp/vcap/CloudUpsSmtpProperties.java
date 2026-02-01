package com.example.lms.btp.smtp.vcap;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.smtp.ups")
public record CloudUpsSmtpProperties(
      //  @NotBlank
        String host,
        int port,
        String user,
        //@NotNull
        String password,
       // @NotBlank
        String from
) {}
