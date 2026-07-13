package com.zsecurity.demo.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderFullDetails {

    List<OrderDto> orderDtoList;
    UserAddressDetails userAddressDetails;
    private String paymentMethod;         // "ONLINE" or "COD"
    private Map<String, String> paymentDetails;
}
