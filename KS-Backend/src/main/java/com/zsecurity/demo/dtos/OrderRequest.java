package com.zsecurity.demo.dtos;

import com.zsecurity.demo.entity.OrderDto;
import com.zsecurity.demo.entity.UserAddressDetails;
import lombok.Data;
import java.util.List;

@Data
public class OrderRequest {

    private UserAddressDetails userAddressDetails;
    private List<OrderDto> orderDtoList;

    private String paymentMethod;   // "COD" / "ONLINE"
    private PaymentDetails paymentDetails;
}
