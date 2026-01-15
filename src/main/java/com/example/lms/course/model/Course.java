package com.example.lms.course.model;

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
public class Course {

    @Id
    @GeneratedValue
    private UUID id;

    private String title;
    private String description;
    private BigDecimal price;
    private BigDecimal coinsPaid;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<StudentCourse> studentCourses;

//    public Set<Student> getStudents() {
//        return studentCourses == null ? Set.of() :
//                studentCourses.stream()
//                        .map(StudentCourse::getStudent)
//                        .collect(Collectors.toSet());
//    }

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    private Set<Lesson> lessons;

    @OneToOne(mappedBy = "course", cascade = CascadeType.ALL)
    private CourseSettings settings;
}
