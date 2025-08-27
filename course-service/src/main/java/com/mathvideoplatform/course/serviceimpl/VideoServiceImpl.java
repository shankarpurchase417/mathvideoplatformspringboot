package com.mathvideoplatform.course.serviceimpl;

import com.mathvideoplatform.course.dto.VideoDto;
import com.mathvideoplatform.course.entity.Course;
import com.mathvideoplatform.course.entity.Video;
import com.mathvideoplatform.course.repository.CourseRepository;
import com.mathvideoplatform.course.repository.VideoRepository;
import com.mathvideoplatform.course.service.S3Service;
import com.mathvideoplatform.course.service.VideoService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class VideoServiceImpl implements VideoService {

    @Autowired
    private VideoRepository videoRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private S3Service s3Service;

    private VideoDto convertToDto(Video video) {
        VideoDto videoDto = new VideoDto();
        BeanUtils.copyProperties(video, videoDto);
        videoDto.setCourseId(video.getCourse().getId());
        return videoDto;
    }

    @Override
    public VideoDto saveVideo(MultipartFile videoFile, MultipartFile thumbnailFile, VideoDto videoDto) throws IOException {
        // 1) Upload to S3
        String videoUrl = s3Service.uploadFile(videoFile, "videos");
        String thumbnailUrl = null;

        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            thumbnailUrl = s3Service.uploadFile(thumbnailFile, "thumbnails");
        }

        // 2) DTO me set karo
        videoDto.setGcsUrl(videoUrl);
        videoDto.setThumbnailUrl(thumbnailUrl);

        // 3) DB me save karo
        Video video = new Video();
        BeanUtils.copyProperties(videoDto, video);

        Course course = courseRepository.findById(videoDto.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found"));
        video.setCourse(course);

        Video saved = videoRepository.save(video);
        return convertToDto(saved);
    }

    @Override
    public List<VideoDto> getDemoVideosByCourseId(Long courseId) {
        return videoRepository.findByCourseIdAndDemoTrue(courseId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<VideoDto> getPaidVideosByCourseId(Long courseId) {
        return videoRepository.findByCourseId(courseId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<VideoDto> getAllVideos() {
        return videoRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    @Override
    public VideoDto updateVideo(Long id,
                                VideoDto videoDto,
                                MultipartFile videoFile,
                                MultipartFile thumbnailFile) throws IOException {

        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        // ✅ Agar naya video aaya to purana delete karke naya upload
        if (videoFile != null && !videoFile.isEmpty()) {
            if (video.getGcsUrl() != null) {
                s3Service.deleteFile(video.getGcsUrl());
            }
            String newVideoUrl = s3Service.uploadFile(videoFile, "videos");
            video.setGcsUrl(newVideoUrl);
        }

        // ✅ Agar naya thumbnail aaya to purana delete karke naya upload
        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            if (video.getThumbnailUrl() != null) {
                s3Service.deleteFile(video.getThumbnailUrl());
            }
            String newThumbUrl = s3Service.uploadFile(thumbnailFile, "thumbnails");
            video.setThumbnailUrl(newThumbUrl);
        }

        // ✅ DTO ke fields update
        if (videoDto.getTitle() != null) video.setTitle(videoDto.getTitle());
        if (videoDto.getDescription() != null) video.setDescription(videoDto.getDescription());
        video.setDemo(videoDto.isDemo());
        video.setDuration(videoDto.getDuration());

        if (videoDto.getCourseId() != null) {
            Course course = courseRepository.findById(videoDto.getCourseId())
                    .orElseThrow(() -> new RuntimeException("Course not found"));
            video.setCourse(course);
        }

        Video updatedVideo = videoRepository.save(video);
        return convertToDto(updatedVideo);
    }

    @Override
    public void deleteVideo(Long id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Video not found"));

        // ✅ Delete S3 se bhi
        if (video.getGcsUrl() != null) {
            s3Service.deleteFile(video.getGcsUrl());
        }
        if (video.getThumbnailUrl() != null) {
            s3Service.deleteFile(video.getThumbnailUrl());
        }

        videoRepository.deleteById(id);
    }

    @Override
    public VideoDto getVideoById(Long id) {
        Optional<Video> video = videoRepository.findById(id);
        return video.map(this::convertToDto).orElse(null);
    }
}

