package com.example.lms.config.audit;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;

import static java.util.Objects.isNull;

@Component("auditorAware")
public class SecurityAuditorAware implements AuditorAware<String> {

    private static String MAIL = "email";
    private static String ANONYMOUSUSER = "anonymousUser";
    private static String SYSTEM = "system";
    private static String USER_NAME = "user_name";
    private static String PREFERRED_USERNAME = "preferred_username";


    @Override
    public Optional<String> getCurrentAuditor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (isNull(auth) || !auth.isAuthenticated() || ANONYMOUSUSER.equals(auth.getPrincipal())) {
            return Optional.of(SYSTEM);
        }

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            Jwt jwt = jwtAuth.getToken();

            String email = jwt.getClaimAsString(MAIL);
            if (!isNull(email) && !email.isBlank()) {
                return Optional.of(email);
            }

            String userName = jwt.getClaimAsString(USER_NAME);
            if (!isNull(userName) && !userName.isBlank()) {
                return Optional.of(userName);
            }

            String preferred = jwt.getClaimAsString(PREFERRED_USERNAME);
            if (!isNull(preferred) && !preferred.isBlank()) {
                return Optional.of(preferred);
            }

            String sub = jwt.getSubject();
            if (!isNull(sub) && !sub.isBlank()) {
                return Optional.of(sub);
            }
        }

        String name = auth.getName();
        return (isNull(name) || name.isBlank()) ? Optional.of(SYSTEM) : Optional.of(name);
    }
}

