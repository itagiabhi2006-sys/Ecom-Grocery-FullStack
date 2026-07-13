package com.zsecurity.demo.entity;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderItemDto {

    private ProductDto prodId;
    private int quantity;
    private double price;
}
