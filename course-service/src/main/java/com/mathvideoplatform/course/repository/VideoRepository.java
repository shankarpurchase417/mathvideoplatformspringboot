package com.mathvideoplatform.course.repository;

import com.mathvideoplatform.course.entity.Video;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoRepository extends JpaRepository<Video, Long> {

    // Custom query to find demo videos for a specific course
	 List<Video> findByCourseIdAndDemoTrue(Long courseId);

    // Custom query to find all videos for a specific course
    List<Video> findByCourseId(Long courseId);
}
