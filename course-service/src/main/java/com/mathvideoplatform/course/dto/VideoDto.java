package com.mathvideoplatform.course.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VideoDto {

    private Long id;
    private String title;
    private String description;   // <-- added
    private Integer duration;     // <-- added (in seconds, or minutes if you prefer)
    private String gcsUrl;
    private String thumbnailUrl;

    private boolean demo;         // simple field name, no @Column needed in DTO

    private Long courseId;
}


