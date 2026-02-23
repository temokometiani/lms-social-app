package com.example.lms.config.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static java.util.Objects.isNull;
import java.util.stream.Stream;

@Component("auditorAware")
public class SecurityAuditorAware implements AuditorAware<String> {

    private static final String MAIL = "email";
    private static final String ANONYMOUSUSER = "anonymousUser";
    private static final String SYSTEM = "system";
    private static final String USER_NAME = "user_name";
    private static final String PREFERRED_USERNAME = "preferred_username";


    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (isNull(auth) || !auth.isAuthenticated() || ANONYMOUSUSER.equals(auth.getPrincipal())) {
            return Optional.of(SYSTEM);
        }

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();

            return firstNonBlank(
                    jwt.getClaimAsString(PREFERRED_USERNAME),
                    jwt.getClaimAsString(USER_NAME),
                    jwt.getClaimAsString(MAIL),
                    jwt.getSubject()
            ).or(() -> firstNonBlank(auth.getName()))
                    .or(() -> Optional.of(SYSTEM));
        }

        String name = auth.getName();
        return (isNull(name) || name.isBlank()) ? Optional.of(SYSTEM) : Optional.of(name);
    }

    private Optional<String> firstNonBlank(String... values) {
        return Stream.of(values)
                .filter(v -> v != null && !v.isBlank())
                .findFirst();
    }

}

