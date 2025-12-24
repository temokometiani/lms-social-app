package com.example.lms.student.repository;

import com.example.lms.student.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID> {
    boolean existsByEmail(String email);
//    List<Student> findByCourses_Id(UUID courseId);//  students enrolled in a specific course
    Optional<Student> findByEmail(String email);
    List<Student> findByCoinsGreaterThan(Double coins);// find students with enough coins to enroll
    @Query("""
                select sc.student
                from StudentCourse sc
                where sc.course.id = :courseId
            """)
    List<Student> findStudentsByCourseId(UUID courseId);
}

