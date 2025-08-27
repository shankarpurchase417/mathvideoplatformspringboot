package com.mathvideoplatform.course.service;

import com.mathvideoplatform.course.dto.VideoDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface VideoService {

    // ✅ naya video save karne ke liye
    VideoDto saveVideo(MultipartFile videoFile,
                       MultipartFile thumbnailFile,
                       VideoDto videoDto) throws IOException;

    // ✅ demo videos (frontend ke liye free preview)
    List<VideoDto> getDemoVideosByCourseId(Long courseId);

    // ✅ paid videos (sirf enrolled users ke liye)
    List<VideoDto> getPaidVideosByCourseId(Long courseId);

    // ✅ sabhi videos
    List<VideoDto> getAllVideos();

    // ✅ update with optional new video + thumbnail
    VideoDto updateVideo(Long id,
                         VideoDto videoDto,
                         MultipartFile videoFile,
                         MultipartFile thumbnailFile) throws IOException;

    // ✅ delete video
    void deleteVideo(Long id);

    // ✅ ek video by id
    VideoDto getVideoById(Long id);
}

