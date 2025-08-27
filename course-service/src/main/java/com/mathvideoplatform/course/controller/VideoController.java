package com.mathvideoplatform.course.controller;

import com.mathvideoplatform.course.dto.VideoDto;
import com.mathvideoplatform.course.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/videos")
public class VideoController {

    @Autowired
    private VideoService videoService;
    
    // ================= Create =================
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoDto> createVideo(
            @RequestPart("videoFile") MultipartFile videoFile,
            @RequestPart(value = "thumbnailFile", required = false) MultipartFile thumbnailFile,
            @RequestPart("videoDto") VideoDto videoDto) throws IOException {

        VideoDto savedVideo = videoService.saveVideo(videoFile, thumbnailFile, videoDto);
        return new ResponseEntity<>(savedVideo, HttpStatus.CREATED);
    }

    // ================= Get Demo =================
    @GetMapping("/demo/{courseId}")
    public ResponseEntity<List<VideoDto>> getDemoVideos(@PathVariable Long courseId) {
        List<VideoDto> demoVideos = videoService.getDemoVideosByCourseId(courseId);
        return new ResponseEntity<>(demoVideos, HttpStatus.OK);
    }

    // ================= Get Paid =================
    @GetMapping("/paid/{courseId}")
    public ResponseEntity<List<VideoDto>> getPaidVideos(@PathVariable Long courseId) {
        List<VideoDto> paidVideos = videoService.getPaidVideosByCourseId(courseId);
        return new ResponseEntity<>(paidVideos, HttpStatus.OK);
    }

    // ================= Get All =================
    @GetMapping
    public ResponseEntity<List<VideoDto>> getAllVideos() {
        List<VideoDto> videos = videoService.getAllVideos();
        return new ResponseEntity<>(videos, HttpStatus.OK);
    }

    // ================= Get One =================
    @GetMapping("/{id}")
    public ResponseEntity<VideoDto> getVideoById(@PathVariable Long id) {
        VideoDto videoDto = videoService.getVideoById(id);
        if (videoDto != null) {
            return new ResponseEntity<>(videoDto, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // ================= Update =================
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VideoDto> updateVideo(
            @PathVariable Long id,
            @RequestPart("videoDto") VideoDto videoDto,
            @RequestPart(value = "videoFile", required = false) MultipartFile videoFile,
            @RequestPart(value = "thumbnailFile", required = false) MultipartFile thumbnailFile
    ) throws IOException {

        VideoDto updatedVideo = videoService.updateVideo(id, videoDto, videoFile, thumbnailFile);
        return new ResponseEntity<>(updatedVideo, HttpStatus.OK);
    }

    // ================= Delete =================
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVideo(@PathVariable Long id) {
        videoService.deleteVideo(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

