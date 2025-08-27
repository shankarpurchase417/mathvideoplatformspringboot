package com.mathvideoplatform.admin.service;

import com.mathvideoplatform.admin.dto.VideoDto;
import org.springframework.web.multipart.MultipartFile;

public interface AdminVideoService {
    VideoDto createVideo(VideoDto dto,
                         MultipartFile videoFile,
                         MultipartFile thumbnailFile,
                         String bearerToken) throws Exception;

    VideoDto updateVideo(VideoDto dto,
                         MultipartFile videoFile,
                         MultipartFile thumbnailFile,
                         String bearerToken) throws Exception;
}


