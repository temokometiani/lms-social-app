package com.example.lms.config.i18n;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

@Component
public class StudentLocaleResolver {

    private static final Set<String> SUPPORTED = Set.of("en", "ka");
    private static final Locale DEFAULT = Locale.ENGLISH;

    public Locale resolve(String localeValue) {
        if (localeValue == null) return DEFAULT;

        String normalized = localeValue.trim().toLowerCase();
        if (!SUPPORTED.contains(normalized)) return DEFAULT;

        return Locale.forLanguageTag(normalized);
    }
}
