package com.example.lms.student.model;

import com.example.lms.common.model.AuditableEntity;
import com.example.lms.course.model.Course;
import jakarta.persistence.*;
import lombok.*;
import com.example.lms.student.model.StudentCourse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Entity
@Table(name = "student")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student extends AuditableEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(unique = true)
    private String email;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    private BigDecimal coins;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<StudentCourse> studentCourses;

    @Column(nullable = false, length = 10)
    private String locale;

    public Set<Course> getCourses() {
        return studentCourses == null ? Set.of() :
                studentCourses.stream()
                        .map(StudentCourse::getCourse)
                        .collect(Collectors.toSet());
    }
}
