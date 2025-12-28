package com.example.lms.student.repository;

import com.example.lms.student.helper.StudentCourseId;
import com.example.lms.student.model.StudentCourse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface StudentCourseRepository
        extends JpaRepository<StudentCourse, StudentCourseId> {
         boolean existsByIdStudentIdAndIdCourseId(UUID studentId, UUID courseId);

}

