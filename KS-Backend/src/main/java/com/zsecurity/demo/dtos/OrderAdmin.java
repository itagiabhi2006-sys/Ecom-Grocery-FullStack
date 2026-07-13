package com.zsecurity.demo.dtos;

// ADD this field to your existing OrderAdmin builder class:
//
//   private String refundStatus;
//
// Your full OrderAdmin.java should include:

import com.zsecurity.demo.dtos.ResponseOrderDetails;
import com.zsecurity.demo.entity.UserAddressDetails;
import com.zsecurity.demo.entity.UserDTO;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderAdmin {

    private int orderID;
    private UserDTO userId;
    private int addressId;
    private UserAddressDetails userAddressDetails;
    private LocalDateTime orderedAt;
    private String status;
    private String paymentMode;
    private double totalPrice;
    private String refundStatus;          // ← ADD THIS

    private List<ResponseOrderDetails> ResponseOrderDetails;
}