package com.mathvideoplatform.frontend.dto;

import lombok.Data;

@Data
public class VideoDto {

    private Long id;
    private String title;
    private String gcsUrl;
    private String thumbnailUrl;
    private boolean isDemo;
    private Long courseId;

}
