package com.mathvideoplatform.course.controller;

import com.mathvideoplatform.course.dto.CourseDto;
import com.mathvideoplatform.course.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    public ResponseEntity<CourseDto> createCourse(@RequestBody CourseDto courseDto) {
        CourseDto savedCourse = courseService.saveCourse(courseDto);
        return new ResponseEntity<>(savedCourse, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CourseDto>> getAllCourses() {
        List<CourseDto> courses = courseService.getAllCourses();
        return new ResponseEntity<>(courses, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseDto> getCourseById(@PathVariable Long id) {
        CourseDto course = courseService.getCourseById(id);
        if (course != null) {
            return new ResponseEntity<>(course, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<CourseDto> updateCourse(@PathVariable Long id, @RequestBody CourseDto courseDto) {
        CourseDto updatedCourse = courseService.updateCourse(id, courseDto);
        return new ResponseEntity<>(updatedCourse, HttpStatus.OK);
    }
    
    @GetMapping("/count")
    public ResponseEntity<Long> countCourses() {
        return new ResponseEntity<>(courseService.countCourses(), HttpStatus.OK);
    }
    
    @GetMapping("/{courseId}/check-access")
    public ResponseEntity<Boolean> checkAccess(@PathVariable Long courseId, @RequestParam("userId") Long userId) {
        // Abhi ke liye, hum maan rahe hain ki user ne payment kar di hai
        // Asli logic Payment Microservice se aayega
        boolean hasAccess = true; // Temporary logic
        return new ResponseEntity<>(hasAccess, HttpStatus.OK);
    }
}