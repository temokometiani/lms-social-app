package com.example.lms.lesson.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "classroom_lesson")
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@DiscriminatorValue("CLASSROOM")
public class ClassroomLesson extends Lesson {

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private String room;

    @Column(nullable = false)
    private Integer capacity;
}
