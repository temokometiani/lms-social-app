package com.example.lms.unit;

import com.example.lms.config.i18n.StudentLocaleResolver;
import com.example.lms.mail.LocalizedEmailComposer;
import com.example.lms.mail.MustacheTemplateRenderer;
import com.example.lms.student.model.Student;
import com.samskivert.mustache.Mustache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.DefaultResourceLoader;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class LocalizedEmailComposerTest {

    private LocalizedEmailComposer composer;

    @BeforeEach
    void setUp() {
        Mustache.Compiler compiler = Mustache.compiler();
        MustacheTemplateRenderer renderer =
                new MustacheTemplateRenderer(compiler, new DefaultResourceLoader());

        composer = new LocalizedEmailComposer(new StudentLocaleResolver(), renderer);
    }

    @Test
    void subject_en_isRenderedFromMustache() {
        Student student = Student.builder().firstName("John").locale("en").build();

        String subject = composer.courseReminderSubject(student, "Java");

        assertThat(subject).contains("Java");
        assertThat(subject).contains("starts tomorrow");
    }

    @Test
    void body_en_isRenderedFromMustache() {
        Student student = Student.builder().firstName("John").locale("en").build();

        String body = composer.courseReminderBody(student, "Java", LocalDateTime.of(2026, 2, 20, 9, 0));

        assertThat(body).contains("Hello John");
        assertThat(body).contains("course \"Java\"");
        assertThat(body).contains("2026-02-20 09:00");
        assertThat(body).contains("LMS Team");
    }

    @Test
    void subject_ka_isRenderedFromMustache() {
        Student student = Student.builder().firstName("Nino").locale("ka").build();

        String subject = composer.courseReminderSubject(student, "Java");

        assertThat(subject).contains("Java");
        assertThat(subject).contains("იწყება ხვალ");
    }

    @Test
    void subject_nullLocale_defaultsToEnglish() {
        Student student = Student.builder().firstName("John").locale(null).build();

        String subject = composer.courseReminderSubject(student, "Java");

        assertThat(subject).contains("Java");
        assertThat(subject).contains("starts tomorrow");
    }

    @Test
    void subject_unknownLocale_defaultsToEnglish() {
        Student student = Student.builder().firstName("John").locale("xx").build();

        String subject = composer.courseReminderSubject(student, "Java");

        assertThat(subject).contains("Java");
    }

    @Test
    void body_ka_isRendered() {
        Student student = Student.builder().firstName("Nino").locale("ka").build();

        String body = composer.courseReminderBody(student, "Java", LocalDateTime.of(2026, 2, 20, 9, 0));

        assertThat(body).contains("Nino");
        assertThat(body).contains("Java");
    }
}
