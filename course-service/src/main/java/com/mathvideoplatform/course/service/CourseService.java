package com.mathvideoplatform.course.service;

import com.mathvideoplatform.course.dto.CourseDto;
import java.util.List;

public interface CourseService {

    CourseDto saveCourse(CourseDto courseDto);

    List<CourseDto> getAllCourses();
    
    CourseDto getCourseById(Long id);

    void deleteCourse(Long id);
    
    CourseDto updateCourse(Long id, CourseDto courseDto);
    //Optional<CourseDto> getCourseById(Long id); // yeh method bhi chahiye
//}

    Long countCourses();
}
