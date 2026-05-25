package com.example.ss10ex02.dto;

import lombok.Data;

@Data
public class OrderRequest {
    private Long userId;
    private Double totalAmount;
}
