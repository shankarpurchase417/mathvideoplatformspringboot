package com.mathvideoplatform.payment.dto;

import lombok.Data;

@Data
public class OrderRequestDto {
    private int amount;
    private Long courseId;
    private Long userId;
}
