package com.mathvideoplatform.course.repository;

import com.mathvideoplatform.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    // Basic CRUD operations like save(), findById(), findAll() are now available.
}
