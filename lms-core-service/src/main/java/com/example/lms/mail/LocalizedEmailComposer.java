package com.example.lms.mail;

import com.example.lms.config.i18n.StudentLocaleResolver;
import com.example.lms.student.model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import static java.util.Objects.isNull;

@Component
@RequiredArgsConstructor
public class LocalizedEmailComposer {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private static final String LANG_KA = "ka";
    private static final String LANG_EN = "en";
    private static final String KEY_FIRST_NAME = "firstName";
    private static final String KEY_COURSE_TITLE = "courseTitle";
    private static final String KEY_HAS_START_DATE = "hasStartDate";
    private static final String KEY_START_TEXT = "startText";

    private static final String SUBJECT_TEMPLATE_PATTERN =
            "mail/course-reminder_subject_%s.mustache";

    private static final String BODY_TEMPLATE_PATTERN =
            "mail/course-reminder_body_%s.mustache";

    private final StudentLocaleResolver localeResolver;
    private final MustacheTemplateRenderer templateRenderer;

    public String courseReminderSubject(Student student, String courseTitle) {
        String lang = resolveLang(student);
        String template = SUBJECT_TEMPLATE_PATTERN.formatted(lang);

        return templateRenderer.render(template, Map.of(
                KEY_COURSE_TITLE, courseTitle
        ));
    }

    public String courseReminderBody(Student student, String courseTitle, LocalDateTime startDate) {
        String lang = resolveLang(student);
        String template = BODY_TEMPLATE_PATTERN.formatted(lang);

        return templateRenderer.render(template, Map.of(
                KEY_FIRST_NAME, safe(student.getFirstName()),
                KEY_COURSE_TITLE, courseTitle,
                KEY_HAS_START_DATE, startDate != null,
                KEY_START_TEXT, startDate != null ? startDate.format(DATE_TIME_FORMATTER) : null
        ));
    }

    private String resolveLang(Student student) {
        Locale locale = localeResolver.resolve(student.getLocale());
        return LANG_KA.equals(locale.getLanguage()) ? LANG_KA : LANG_EN;
    }

    private String safe(String value) {
        return isNull(value) ? StringUtils.EMPTY  : value;
    }
}