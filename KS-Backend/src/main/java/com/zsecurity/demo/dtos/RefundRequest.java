package com.zsecurity.demo.dtos;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RefundRequest {

    private String method; // UPI or BANK
    private String upi;

    private String accountNumber;
    private String ifsc;


}
