package com.example.lms.course.model;

import com.example.lms.student.model.Student;
import jakarta.persistence.*;
import lombok.*;
import com.example.lms.student.model.StudentCourse;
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
public class Course {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;
    private String description;
    private Double price;
    private Double coinsPaid;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<StudentCourse> studentCourses;

    // Helper to get all students enrolled in this course
    public Set<Student> getStudents() {
        return studentCourses == null ? Set.of() :
                studentCourses.stream()
                        .map(StudentCourse::getStudent)
                        .collect(Collectors.toSet());
    }

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    private Set<Lesson> lessons;

    @OneToOne(mappedBy = "course", cascade = CascadeType.ALL)
    private CourseSettings settings;
}
