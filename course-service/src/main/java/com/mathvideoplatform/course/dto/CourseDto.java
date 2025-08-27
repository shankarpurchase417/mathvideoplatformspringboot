package com.mathvideoplatform.course.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CourseDto {

    private Long id;
    private String name;
    private String description;
    private double price;
    private String classLevel;
    private List<VideoDto> videos; // List of videos in this course

}
