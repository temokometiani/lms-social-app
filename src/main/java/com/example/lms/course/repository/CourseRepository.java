package com.example.lms.course.repository;

import com.example.lms.course.model.Course;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourseRepository extends JpaRepository<Course, UUID> {

    @EntityGraph(attributePaths = "settings")
    Page<Course> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "settings")
    Optional<Course> findById(UUID id);

    @EntityGraph(attributePaths = "settings")
    List<Course> findAllBySettingsStartDateBetween(LocalDateTime from, LocalDateTime to);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "settings")
    @Query("select c from Course c where c.id = :id")
    Course findByIdForUpdate(@Param("id") UUID id);


}

