package com.zsecurity.demo.entity;


import com.zsecurity.demo.dtos.ProductQuantityResponse;
import com.zsecurity.demo.dtos.ResponseOrderDetails;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderAdmin {

    private int orderID;
    private UserDTO userId;
    private String paymentMode;
    private double totalPrice;
    private LocalDateTime orderedAt;
    private String status;
    private int addressId;
    private UserAddressDetails userAddressDetails;
    private List<ResponseOrderDetails> ResponseOrderDetails;

}
