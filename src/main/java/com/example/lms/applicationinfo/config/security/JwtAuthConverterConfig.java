//package com.example.lms.applicationinfo.config.security;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.convert.converter.Converter;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.oauth2.jwt.Jwt;
//import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
//
//import java.util.Collection;
//import java.util.Set;
//import java.util.stream.Collectors;
//
//@Configuration
//public class JwtAuthConverterConfig {
//
//    @Bean
//    public JwtAuthenticationConverter jwtAuthenticationConverter() {
//        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
//        converter.setJwtGrantedAuthoritiesConverter(new XsuaaScopeToAuthorityConverter());
//        return converter;
//    }
//
//    static class XsuaaScopeToAuthorityConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
//        @Override
//        public Collection<GrantedAuthority> convert(Jwt jwt) {
//            Object scopeObj = jwt.getClaims().get("scope");
//            if (!(scopeObj instanceof Collection<?> scopes)) {
//                return Set.of();
//            }
//
//            return scopes.stream()
//                    .map(Object::toString)
//                    .map(s -> s.substring(s.lastIndexOf('.') + 1))
//                    .map(SimpleGrantedAuthority::new)
//                    .collect(Collectors.toSet());
//        }
//    }
//}