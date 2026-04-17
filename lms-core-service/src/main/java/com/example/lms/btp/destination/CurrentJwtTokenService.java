//package com.example.lms.btp.destination;
//
//import com.example.lms.util.text.*;
//import org.springframework.context.annotation.Profile;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.stereotype.Service;
//
//import static java.util.Objects.isNull;
//
//@Service
//@Profile("cloud")
//public class CurrentJwtTokenService {
//
//    public String getRequiredTokenValue() {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//
//        if (isNull(authentication)) {
//            throw new IllegalStateException(SecurityConstants .AUTH_IS_MISSING_IN_SECURITY_CONTEXT);
//        }
//
//        Object principal = authentication.getPrincipal();
//
//        if (!(principal instanceof Jwt jwt)) {
//            throw new IllegalStateException(SecurityConstants .AUTH_PRINCIPAL_IS_NOT_A_JWT);
//        }
//
//        String tokenValue = jwt.getTokenValue();
//
//        if (isNull(tokenValue)) {
//            throw new IllegalStateException(SecurityConstants .JWT_TOKEN_VALUE_IS_MISSING);
//        }
//
//        if (tokenValue.isBlank()) {
//            throw new IllegalStateException(SecurityConstants .JWT_TOKEN_VALUE_IS_BLANK);
//        }
//
//        return tokenValue;
//    }
//}