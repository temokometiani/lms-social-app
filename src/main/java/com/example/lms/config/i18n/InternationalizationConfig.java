package com.example.lms.config.i18n;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

@Configuration
public class InternationalizationConfig {

    private static final String MESSAGES_PATH = "classpath:i18n/messages";
    private static final String ENCODING = "UTF-8";

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSources = new ReloadableResourceBundleMessageSource();
        messageSources.setBasename(MESSAGES_PATH);
        messageSources.setDefaultEncoding(ENCODING);
        messageSources.setFallbackToSystemLocale(false);
        messageSources.setUseCodeAsDefaultMessage(true);
        return messageSources;
    }
}
