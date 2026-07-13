package com.zsecurity.demo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderDto {

    private String description;
    private int id;
    private String imageURL;
    private double price;
    private int qty;
    private String title;

}
