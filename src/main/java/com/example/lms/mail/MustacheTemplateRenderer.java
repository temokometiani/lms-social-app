package com.example.lms.mail;

import com.samskivert.mustache.Mustache;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class MustacheTemplateRenderer {

    private final Mustache.Compiler mustacheCompiler;
    private final ResourceLoader resourceLoader;

    public String render(String templatePath, Map<String, Object> model) {
        try {
            Resource resource = resourceLoader.getResource("classpath:templates/" + templatePath);
            try (Reader reader = new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8)) {
                return mustacheCompiler.compile(reader).execute(model);
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to render template: " + templatePath, e);
        }
    }
}
