package com.example.lms.mail;

import com.example.lms.config.i18n.StudentLocaleResolver;
import com.example.lms.student.model.Student;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@Component
@RequiredArgsConstructor
public class LocalizedEmailComposer {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final MessageSource messageSource;
    private final StudentLocaleResolver localeResolver;

    public String courseReminderSubject(Student student, String courseTitle) {
        Locale locale = localeResolver.resolve(student.getLocale());
        return messageSource.getMessage(
                "mail.course.reminder.subject",
                new Object[]{courseTitle},
                locale
        );
    }

    public String courseReminderBody(Student student, String courseTitle, LocalDateTime startDate) {
        Locale locale = localeResolver.resolve(student.getLocale());

        String greeting = messageSource.getMessage(
                "mail.course.reminder.greeting",
                new Object[]{student.getFirstName()},
                locale
        );

        String startText = (startDate != null)
                ? startDate.format(DATE_TIME_FORMATTER)
                : messageSource.getMessage("mail.course.reminder.start.default", null, locale);

        String body = messageSource.getMessage(
                "mail.course.reminder.body",
                new Object[]{courseTitle, startText},
                locale
        );

        String footer = messageSource.getMessage(
                "mail.course.reminder.footer",
                null,
                locale
        );

        return greeting + "\n\n" + body + "\n\n" + footer;
    }
}
