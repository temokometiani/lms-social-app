package com.example.lms.course.repository;

import com.example.lms.course.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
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
    @Query("""
        select c
        from Course c
        join c.settings s
        where s.startDate >= :from and s.startDate < :to
    """)
    List<Course> findCoursesStartingBetween(@Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to);
}

