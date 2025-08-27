package com.mathvideoplatform.course.serviceimpl;

import com.mathvideoplatform.course.dto.CourseDto;
import com.mathvideoplatform.course.entity.Course;
import com.mathvideoplatform.course.repository.CourseRepository;
import com.mathvideoplatform.course.service.CourseService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseRepository courseRepository;

    @Override
    public CourseDto saveCourse(CourseDto courseDto) {
        Course course = new Course();
        BeanUtils.copyProperties(courseDto, course);
        Course savedCourse = courseRepository.save(course);
        CourseDto savedCourseDto = new CourseDto();
        BeanUtils.copyProperties(savedCourse, savedCourseDto);
        return savedCourseDto;
    }

    @Override
    public List<CourseDto> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private CourseDto convertToDto(Course course) {
        CourseDto courseDto = new CourseDto();
        BeanUtils.copyProperties(course, courseDto);
        return courseDto;
    }

    @Override
    public CourseDto getCourseById(Long id) {
        Optional<Course> course = courseRepository.findById(id);
        return course.map(this::convertToDto).orElse(null);
    }
    
    @Override
    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }
    
    @Override
    public CourseDto updateCourse(Long id, CourseDto courseDto) {
        Course course = courseRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Course not found"));
        
        BeanUtils.copyProperties(courseDto, course, "id");
        Course updatedCourse = courseRepository.save(course);
        return convertToDto(updatedCourse);
    }
    
    @Override
    public Long countCourses() {
        return courseRepository.count();
    }

    
}
