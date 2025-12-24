package com.example.lms.course.repository;

import com.example.lms.course.model.CourseSettings;
import com.example.lms.course.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseSettingsRepository extends JpaRepository<CourseSettings, UUID> {

    CourseSettings findByCourse_Id(UUID courseId);    // Get settings for a specific course

}
