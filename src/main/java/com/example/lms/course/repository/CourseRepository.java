package com.example.lms.course.repository;

import com.example.lms.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByStudents_Id(UUID studentId);    // find courses a student is enrolled in

}
