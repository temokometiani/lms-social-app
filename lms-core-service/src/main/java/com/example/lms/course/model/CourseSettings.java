package com.example.lms.course.model;

import com.example.lms.common.model.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "course_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseSettings extends AuditableEntity {

    @Id
    @GeneratedValue
    private UUID id;

    private LocalDateTime startDate;

    private LocalDateTime endDate;

    private Boolean isPublic;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", unique = true)
    private Course course;
}
