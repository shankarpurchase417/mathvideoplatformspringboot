package com.mathvideoplatform.frontend.dto;

import lombok.Data;

@Data
public class TransactionResponseDto {
    private String orderId;
    private int amount;
    private String currency;
    private String name;
    private String email;
    private String contact;
}
