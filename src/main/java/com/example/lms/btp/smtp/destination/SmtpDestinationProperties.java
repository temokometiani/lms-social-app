package com.example.lms.btp.smtp.destination;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SmtpDestinationProperties(
        @JsonAlias({"mail.host"})
        String host,

        @JsonAlias({"mail.port"})
        Integer port,

        @JsonAlias({"mail.username"})
        String username,

        @JsonAlias({"mail.password"})
        String password,

        @JsonAlias({"mail.from"})
        String from
) {}
