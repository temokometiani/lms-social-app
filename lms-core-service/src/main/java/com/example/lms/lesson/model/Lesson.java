package com.example.lms.lesson.model;

import com.example.lms.common.model.AuditableEntity;
import com.example.lms.course.model.Course;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Entity
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "lesson")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "lesson_type")
public class Lesson extends AuditableEntity {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;
    private Integer duration;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course course;

    @Column(name = "course_id", insertable = false, updatable = false)
    private UUID courseId;
}

