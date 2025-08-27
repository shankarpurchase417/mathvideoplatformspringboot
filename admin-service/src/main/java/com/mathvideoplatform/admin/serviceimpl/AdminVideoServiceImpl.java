package com.mathvideoplatform.admin.serviceimpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mathvideoplatform.admin.dto.VideoDto;
import com.mathvideoplatform.admin.service.AdminVideoService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AdminVideoServiceImpl implements AdminVideoService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${course.service.url}")
    private String courseServiceBaseUrl; // e.g. http://localhost:8082

    public AdminVideoServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public VideoDto createVideo(VideoDto dto,
                                MultipartFile videoFile,
                                MultipartFile thumbnailFile,
                                String bearerToken) throws Exception {

        // 1) Multipart body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // 1a) DTO ko JSON part ke roop me bhejna
        String dtoJson = objectMapper.writeValueAsString(dto);
        HttpHeaders jsonPartHeaders = new HttpHeaders();
        jsonPartHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> dtoPart = new HttpEntity<>(dtoJson, jsonPartHeaders);
        body.add("videoDto", dtoPart);

        // 1b) Video file (required for create)
        if (videoFile == null || videoFile.isEmpty()) {
            throw new IllegalArgumentException("Video file is required for creating a video.");
        }
        body.add("videoFile", toFilePart(videoFile, "videoFile"));

        // 1c) Thumbnail (optional)
        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            body.add("thumbnailFile", toFilePart(thumbnailFile, "thumbnailFile"));
        }

        // 2) Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        if (bearerToken != null) headers.setBearerAuth(bearerToken);

        HttpEntity<MultiValueMap<String, Object>> request =
                new HttpEntity<>(body, headers);

        // 3) Call course-service
        ResponseEntity<VideoDto> resp = restTemplate.exchange(
                courseServiceBaseUrl + "/videos",
                HttpMethod.POST,
                request,
                VideoDto.class
        );

        return resp.getBody();
    }

    @Override
    public VideoDto updateVideo(VideoDto dto,
                                MultipartFile videoFile,
                                MultipartFile thumbnailFile,
                                String bearerToken) throws Exception {
        if (dto.getId() == null) {
            throw new IllegalArgumentException("Video ID is required for update.");
        }

        // 1) Multipart body
        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();

        // 1a) DTO ko JSON ke roop me bhejna
        String dtoJson = objectMapper.writeValueAsString(dto);
        HttpHeaders jsonPartHeaders = new HttpHeaders();
        jsonPartHeaders.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> dtoPart = new HttpEntity<>(dtoJson, jsonPartHeaders);
        body.add("videoDto", dtoPart);

        // 1b) Agar naya video file diya gaya hai
        if (videoFile != null && !videoFile.isEmpty()) {
            body.add("videoFile", toFilePart(videoFile, "videoFile"));
        }

        // 1c) Agar naya thumbnail diya gaya hai
        if (thumbnailFile != null && !thumbnailFile.isEmpty()) {
            body.add("thumbnailFile", toFilePart(thumbnailFile, "thumbnailFile"));
        }

        // 2) Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);
        if (bearerToken != null) headers.setBearerAuth(bearerToken);

        HttpEntity<MultiValueMap<String, Object>> request =
                new HttpEntity<>(body, headers);

        // 3) PUT request course-service ko
        ResponseEntity<VideoDto> resp = restTemplate.exchange(
                courseServiceBaseUrl + "/videos/" + dto.getId(),
                HttpMethod.PUT,
                request,
                VideoDto.class
        );

        return resp.getBody();
    }
    
 // ---- helper method ----
    private HttpEntity<ByteArrayResource> toFilePart(MultipartFile file, String fieldName) throws Exception {
        ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
            @Override
            public String getFilename() {
                return file.getOriginalFilename();
            }
        };
        HttpHeaders partHeaders = new HttpHeaders();
        partHeaders.setContentType(MediaType.parseMediaType(file.getContentType()));
        ContentDisposition cd = ContentDisposition
                .formData()
                .name(fieldName)
                .filename(file.getOriginalFilename())
                .build();
        partHeaders.setContentDisposition(cd);
        return new HttpEntity<>(resource, partHeaders);
    }

}

