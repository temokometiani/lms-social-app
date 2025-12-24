package com.example.lms.course.repository;

import com.example.lms.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {

    @Query("""
                select sc.course
                from StudentCourse sc
                where sc.student.id = :studentId
            """)
    List<Course> findCoursesByStudentId(UUID studentId);
}

