package com.zsecurity.demo.dtos;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResponseOrderDetails {
    private int orderId;
    private LocalDateTime timeOfOrder;
    private double totalPrice;
    private String status;
    private List<ProductQuantityResponse> productList;
}

