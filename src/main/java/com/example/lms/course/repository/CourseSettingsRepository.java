package com.example.lms.course.repository;

import com.example.lms.course.model.CourseSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CourseSettingsRepository extends JpaRepository<CourseSettings, UUID> {

    CourseSettings findByCourseId(UUID courseId);    // Get settings for a specific course

}
