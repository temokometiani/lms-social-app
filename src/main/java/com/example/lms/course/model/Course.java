package com.example.lms.course.model;

import com.example.lms.common.model.AuditableEntity;
import com.example.lms.lesson.model.Lesson;
import com.example.lms.student.model.Student;
import jakarta.persistence.*;
import lombok.*;
import com.example.lms.student.model.StudentCourse;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "course")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course extends AuditableEntity {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;
    private String description;
    private BigDecimal price;

    @Column(name = "coins_paid")
    private BigDecimal coinsPaid;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<StudentCourse> studentCourses;


    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    private Set<Lesson> lessons;

    @OneToOne(mappedBy = "course", cascade = CascadeType.ALL,fetch = FetchType.LAZY)
    private CourseSettings settings;
}
