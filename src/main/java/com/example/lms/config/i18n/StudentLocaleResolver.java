package com.example.lms.config.i18n;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

import static java.util.Objects.isNull;

@Component
public class StudentLocaleResolver {

    private static final Set<String> SUPPORTED = Set.of("en", "ka");
    private static final Locale DEFAULT = Locale.ENGLISH;

    public Locale resolve(String localeValue) {
        if (isNull(localeValue)) {
            return DEFAULT;
        }

        String normalized = localeValue.trim().toLowerCase();
        if (!SUPPORTED.contains(normalized)) {
            return DEFAULT;
        }

        return Locale.forLanguageTag(normalized);
    }
}
