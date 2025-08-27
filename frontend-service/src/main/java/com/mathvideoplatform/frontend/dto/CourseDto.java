package com.mathvideoplatform.frontend.dto;

import lombok.Data;
import java.util.List;

@Data
public class CourseDto {

    private Long id;
    private String name;
    private String description;
    private double price;
    private String classLevel;
    private List<VideoDto> videos; // List of videos in this course

}