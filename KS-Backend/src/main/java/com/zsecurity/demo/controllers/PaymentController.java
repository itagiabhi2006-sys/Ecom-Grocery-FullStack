package com.zsecurity.demo.controllers;

import com.zsecurity.demo.dtos.RazorpayOrderRequest;
import com.zsecurity.demo.dtos.PaymentDetails;
import com.zsecurity.demo.entity.Orders;
import com.zsecurity.demo.repositories.OrderRepo;
import com.zsecurity.demo.services.RazorpayService;
import com.zsecurity.demo.services.Services;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private RazorpayService razorpayService;

    @Autowired
    OrderRepo orderRepo;

    @Autowired
    Services services;

    @PostMapping("/create-razorpay-order")
    public ResponseEntity<?> createOrder(@RequestBody RazorpayOrderRequest req) {
        try {
            return ResponseEntity.ok(razorpayService.createOrder(req.getAmount()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed: " + e.getMessage());
        }
    }




}
