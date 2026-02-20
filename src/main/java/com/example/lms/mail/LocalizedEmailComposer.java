package com.example.lms.mail;

import com.example.lms.config.i18n.StudentLocaleResolver;
import com.example.lms.student.model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
public class LocalizedEmailComposer {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final StudentLocaleResolver localeResolver;
    private final MustacheTemplateRenderer templateRenderer;

    public String courseReminderSubject(Student student, String courseTitle) {
        String lang = resolveLang(student);
        String template = "mail/course-reminder_subject_" + lang + ".mustache";

        return templateRenderer.render(template, Map.of(
                "courseTitle", courseTitle
        ));
    }

    public String courseReminderBody(Student student, String courseTitle, LocalDateTime startDate) {
        String lang = resolveLang(student);
        String template = "mail/course-reminder_body_" + lang + ".mustache";

        return templateRenderer.render(template, Map.of(
                "firstName", safe(student.getFirstName()),
                "courseTitle", courseTitle,
                "hasStartDate", startDate != null,
                "startText", startDate != null ? startDate.format(DATE_TIME_FORMATTER) : null
        ));
    }

    private String resolveLang(Student student) {
        Locale locale = localeResolver.resolve(student.getLocale());
        return "ka".equals(locale.getLanguage()) ? "ka" : "en";
    }

    private String safe(String value) {
        return isNull(value) ? "" : value;
    }
}