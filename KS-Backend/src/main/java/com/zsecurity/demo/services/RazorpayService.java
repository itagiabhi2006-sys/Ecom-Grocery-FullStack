package com.zsecurity.demo.services;

import com.razorpay.Payment;
import com.razorpay.Refund;
import com.razorpay.RazorpayClient;
import com.zsecurity.demo.config.RazorpayConfig;
import com.zsecurity.demo.entity.Orders;
import com.zsecurity.demo.repositories.OrderRepo;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class RazorpayService {

    @Autowired
    private RazorpayConfig razorpayConfig;

    @Autowired
    private OrderRepo orderRepo;

    /**
     * Creates a Razorpay order for the given amount (in paise)
     */
    public JSONObject createOrder(Integer amountInPaise) throws Exception {
        RazorpayClient client = new RazorpayClient(
                razorpayConfig.getKeyId(), razorpayConfig.getKeySecret());

        JSONObject options = new JSONObject();
        options.put("amount", amountInPaise);
        options.put("currency", "INR");
        options.put("receipt", "order_rcptid_" + System.currentTimeMillis());

        com.razorpay.Order order = client.orders.create(options);
        return order.toJson();
    }

    /**
     * Issues a full refund for an online-paid order via Razorpay.
     * The razorpayPaymentId must be stored on the Orders entity.
     *
     * @return Refund ID from Razorpay
     */
    public String refundOnlinePayment(Orders order) throws Exception {
        if (order.getRazorpayPaymentId() == null || order.getRazorpayPaymentId().isBlank()) {
            throw new RuntimeException("No Razorpay payment ID found for order #" + order.getId());
        }

        RazorpayClient client = new RazorpayClient(
                razorpayConfig.getKeyId(), razorpayConfig.getKeySecret());

        // Amount in paise (Razorpay expects paise)
        long amountInPaise = (long) (order.getTotalPrice() * 100);

        JSONObject refundRequest = new JSONObject();
        refundRequest.put("amount", amountInPaise);
        refundRequest.put("speed", "normal"); // or "optimum" for instant refunds

        Refund refund = client.payments.refund(order.getRazorpayPaymentId(), refundRequest);

        // Persist refund info
        order.setRefundStatus("COMPLETED");
        orderRepo.save(order);

        return refund.get("id");
    }
}