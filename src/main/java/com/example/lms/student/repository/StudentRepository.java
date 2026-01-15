package com.example.lms.student.repository;

import com.example.lms.student.model.Student;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentRepository extends JpaRepository<Student, UUID> {
    boolean existsByEmail(String email);
//
//    Optional<Student> findByEmail(String email);
//
//    List<Student> findByCoinsGreaterThan(BigDecimal coins);// find students with enough coins to enroll

    @Query("""
                select sc.student
                from StudentCourse sc
                where sc.course.id = :courseId
            """)
    List<Student> findStudentsByCourseId(UUID courseId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Student s where s.id = :id")
    Student findByIdForUpdate(@Param("id") UUID id);

//    @Query("""
//        select s
//        from Student s
//        join StudentCourse e on e.student = s
//        where e.course.id = :courseId
//    """)
//    List<Student> findEnrolledStudents(@Param("courseId") UUID courseId);

}

