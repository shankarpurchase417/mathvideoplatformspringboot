package com.mathvideoplatform.course.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "videos")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Video {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;   // <-- added

    private Integer duration;     // <-- added

    private String gcsUrl;        // AWS S3 URL
    private String thumbnailUrl;

    @Column(name = "is_demo")
    private boolean demo;

    @ManyToOne
    @JoinColumn(name = "course_id") // FK to Course
    private Course course;
}
