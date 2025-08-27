package com.mathvideoplatform.frontend.dto;

import lombok.Data;

@Data
public class OrderRequestDto {
    private int amount;
    private Long courseId;
    private Long userId;
}
