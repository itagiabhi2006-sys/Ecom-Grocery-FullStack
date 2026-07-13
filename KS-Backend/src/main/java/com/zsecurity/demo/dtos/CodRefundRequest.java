package com.zsecurity.demo.dtos;

import lombok.Data;

@Data
public class CodRefundRequest {
    private String refundMethod;   // "UPI" or "BANK"
    private String refundUpi;      // filled when refundMethod = UPI
    private String bankAccount;    // filled when refundMethod = BANK
    private String bankIfsc;       // filled when refundMethod = BANK
}