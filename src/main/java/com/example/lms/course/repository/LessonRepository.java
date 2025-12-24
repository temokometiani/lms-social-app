package com.example.lms.course.repository;


import com.example.lms.course.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    List<Lesson> findByCourse_Id(UUID courseId);    // Get lessons by course

    List<Lesson> findByCourse_IdAndTitleContainingIgnoreCase(UUID courseId, String title);    // find lesson by title and course
}