package com.example.lms.mail;

import com.example.lms.config.i18n.StudentLocaleResolver;
import com.example.lms.student.model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class LocalizedEmailComposer {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final String DEFAULT_START_TEXT_EN = "tomorrow";
    private static final String DEFAULT_START_TEXT_KA = "ხვალ";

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

        String startText = (startDate != null)
                ? startDate.format(DATE_TIME_FORMATTER)
                : defaultStartText(lang);

        String template = "mail/course-reminder_body_" + lang + ".mustache";

        return templateRenderer.render(template, Map.of(
                "firstName", safe(student.getFirstName()),
                "courseTitle", courseTitle,
                "startText", startText
        ));
    }

    private String resolveLang(Student student) {
        Locale locale = localeResolver.resolve(student.getLocale());
        String lang = locale.getLanguage();
        return ("ka".equals(lang) ? "ka" : "en");
    }

    private String defaultStartText(String lang) {
        return "ka".equals(lang) ? DEFAULT_START_TEXT_KA : DEFAULT_START_TEXT_EN;
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
