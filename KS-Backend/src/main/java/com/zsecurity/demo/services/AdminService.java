package com.zsecurity.demo.services;

import com.zsecurity.demo.dtos.ResponseOrderDetails;
import com.zsecurity.demo.dtos.OrderAdmin;
import com.zsecurity.demo.entity.*;
import com.zsecurity.demo.repositories.*;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminService {

    @Autowired
    Services services;

    @Autowired
    UserRepo userRepo;

    @Autowired
    ProdServices prodServices;

    @Autowired
    CateRepo cateRepo;

    @Autowired
    ProdRepo prodRepo;

    @Autowired
    OrderRepo orderRepo;

    @Autowired
    TrackingRepo trackingRepo;

    @Autowired
    RazorpayService razorpayService;

    // ──────────────────────────────────────────────────────────────
    // AUTH
    // ──────────────────────────────────────────────────────────────

    public UserDTO logIn(@Valid Users users, HttpServletResponse response) {
        Users users1 = userRepo.findByEmail(users.getEmail()).orElseThrow();
        if (users1.getRoles().name().equals("ADMIN")) {
            return services.logIn(users, response);
        }
        throw new RuntimeException("Invalid Admin Credentials");
    }

    // ──────────────────────────────────────────────────────────────
    // PRODUCTS / CATEGORIES
    // ──────────────────────────────────────────────────────────────

    public List<Products> getAllProducts() {
        return prodServices.getAllProducts();
    }

    public List<Categories> getAllCategories() {
        return prodServices.getAllCategories();
    }

    public Products addProduct(ProductDto products) {
        Categories categories = cateRepo.findById(products.getCatId()).orElseThrow();
        Products products1 = Products.builder()
                .title(products.getTitle())
                .price(products.getPrice())
                .imageURL(products.getImageURL())
                .description(products.getDescription())
                .categories(categories)
                .stock(products.getStock())
                .build();
        return prodServices.addProduct(products1);
    }

    public Categories addCategories(Categories categories) {
        return prodServices.addCategories(categories);
    }

    public Products assignCategoryToProduct(int pid, int cid) {
        return prodServices.assignCategoryToProduct(pid, cid);
    }

    public void deleteUserById(long id) {
        userRepo.deleteById(id);
    }

    public List<UserDTO> getAllUserReg() {
        List<Users> users = userRepo.findAll();
        return users.stream().map(users1 -> UserDTO.builder()
                .id(users1.getId())
                .dob(users1.getDob())
                .roles(String.valueOf(users1.getRoles()))
                .firstName(users1.getFirstName())
                .email(users1.getEmail())
                .lastName(users1.getLastName())
                .gender(users1.getGender())
                .imageURL(users1.getImageLink())
                .isActiveNow(users1.getIsActiveNow())
                .isActive(users1.getIsActive())
                .build()
        ).toList();
    }

    public void disableUser(String email) {
        Users users = userRepo.findByEmail(email).orElseThrow();
        users.setIsActiveNow(false);
        users.setIsActive(false);
        userRepo.save(users);
    }

    // ──────────────────────────────────────────────────────────────
    // ORDERS
    // ──────────────────────────────────────────────────────────────

    public List<OrderAdmin> getAllOrderPlaced() {
        List<Orders> orders = orderRepo.findAll();
        List<OrderAdmin> orderAdminList = new ArrayList<>();

        for (Orders order : orders) {
            UserDTO userDTO = UserDTO.builder()
                    .dob(order.getUserId().getDob())
                    .roles(String.valueOf(order.getUserId().getRoles()))
                    .email(order.getUserId().getEmail())
                    .gender(order.getUserId().getGender())
                    .id(order.getUserId().getId())
                    .isActive(order.getUserId().getIsActive())
                    .imageURL(order.getUserId().getImageLink())
                    .firstName(order.getUserId().getFirstName())
                    .lastName(order.getUserId().getLastName())
                    .build();

            List<ResponseOrderDetails> responseOrderDetails = prodServices.getOrderDetails(order.getUserId());
            List<ResponseOrderDetails> filtered = responseOrderDetails.stream()
                    .filter(r -> r.getOrderId() == order.getId())
                    .toList();

            OrderAdmin orderAdmin = OrderAdmin.builder()
                    .userId(userDTO)
                    .addressId(order.getUserAddressDetails().getId())
                    .orderedAt(order.getOrderedAt())
                    .userAddressDetails(order.getUserAddressDetails())
                    .orderID(order.getId())
                    .status(order.getStatus())
                    .paymentMode(order.getPaymentMethod())
                    .ResponseOrderDetails(filtered)
                    .totalPrice(order.getTotalPrice())
                    .refundStatus(order.getRefundStatus())
                    .build();

            orderAdminList.add(orderAdmin);
        }

        return orderAdminList;
    }

    /**
     * Core status update — handles all 3 refund scenarios:
     *
     *  SCENARIO 1: COD + Canceled (before delivery)
     *    paymentMethod=COD, stage=Canceled → no refund, just restock
     *
     *  SCENARIO 2: COD + Return requested → admin marks Returned
     *    paymentMethod=COD, stage=Returned → manual refund (bank/UPI stored on order)
     *    Admin uses a separate endpoint to collect bank details and mark refund complete.
     *
     *  SCENARIO 3: Online + Canceled OR Returned
     *    paymentMethod=ONLINE, stage=Canceled or Returned → auto Razorpay refund
     */
    public void updateTrackRecord(int orderId, String stage, String desc) {
        Orders order = orderRepo.findById(orderId).orElseThrow();

        // Save tracking record — note updatedBy depends on caller; admin calls this via /admin/ endpoint
        OrderTracking tracking = OrderTracking.builder()
                .updatedBy("ADMIN")
                .updatedTime(LocalDateTime.now())
                .ordersId(order)
                .stage(stage)
                .description(desc)
                .build();
        trackingRepo.save(tracking);

        // Update status and description — do NOT overwrite orderedAt (that's the original order date)
        order.setStatus(stage);
        order.setDescription(desc);

        // Null-safe payment method check
        String payMethod = order.getPaymentMethod() == null ? "" : order.getPaymentMethod().trim();
        boolean isOnline = payMethod.equalsIgnoreCase("ONLINE") || payMethod.equalsIgnoreCase("RAZORPAY");
        boolean isCod    = payMethod.equalsIgnoreCase("COD");

        // ── SCENARIO 1: COD canceled (before delivery) ──────────────────────────────
        // No money was ever paid online, so no refund needed. Just restock.
        if (isCod && "Canceled".equalsIgnoreCase(stage)) {
            order.setRefundStatus("NONE");
            restockItems(order);
        }

        // ── SCENARIO 2: COD returned (customer paid cash, wants money back) ─────────
        // Admin must manually transfer money back via UPI or bank, then call
        // POST /admin/mark-cod-refund-complete/{orderId} to close the loop.
        else if (isCod && "Returned".equalsIgnoreCase(stage)) {
            order.setRefundStatus("REQUESTED");
            restockItems(order);
        }

        // ── SCENARIO 3: Online payment — canceled OR returned ────────────────────────
        // Automatically trigger Razorpay refund to the original payment source.
        else if (isOnline && ("Canceled".equalsIgnoreCase(stage) || "Returned".equalsIgnoreCase(stage))) {
            try {
                String refundId = razorpayService.refundOnlinePayment(order);
                order.setRefundStatus("COMPLETED");
                order.setDescription(desc + " | Razorpay Refund ID: " + refundId);
            } catch (Exception e) {
                order.setRefundStatus("FAILED");
                order.setDescription(desc + " | Refund FAILED: " + e.getMessage());
            }
            restockItems(order);
        }

        // Save and immediately flush to DB so refundStatus is persisted in this transaction
        Orders saved = orderRepo.save(order);
        orderRepo.flush();
    }

    /**
     * User-initiated return — called from customer-facing controller.
     * Only sets status to "Return", does NOT do refund (admin processes later).
     */
    public void customerRequestReturn(int orderId, String userId, String desc) {
        Orders order = orderRepo.findById(orderId).orElseThrow();

        // Verify order belongs to this user
        if (!String.valueOf(order.getUserId().getId()).equals(userId)) {
            throw new RuntimeException("Order does not belong to this user");
        }
        if (!"Delivered".equalsIgnoreCase(order.getStatus())) {
            throw new RuntimeException("Can only return a Delivered order");
        }

        OrderTracking tracking = OrderTracking.builder()
                .updatedBy("USER")
                .updatedTime(LocalDateTime.now())
                .ordersId(order)
                .stage("Return")
                .description(desc)
                .build();
        trackingRepo.save(tracking);

        order.setStatus("Return");
        order.setDescription(desc);
        orderRepo.save(order);
        orderRepo.flush();
    }

    /**
     * Admin marks a COD refund as manually completed (bank transfer / UPI).
     * Call this after you've actually transferred the money.
     */
    public void markCodRefundComplete(int orderId, String refundMethod,
                                      String refundUpi, String bankAccount, String bankIfsc) {
        Orders order = orderRepo.findById(orderId).orElseThrow();

        if (!"COD".equalsIgnoreCase(order.getPaymentMethod())) {
            throw new RuntimeException("Order #" + orderId + " is not a COD order");
        }

        order.setRefundMethod(refundMethod);
        order.setRefundUpi(refundUpi);
        order.setBankAccountNumber(bankAccount);
        order.setBankIfsc(bankIfsc);
        order.setRefundStatus("COMPLETED");

        orderRepo.save(order);

        // Tracking record
        OrderTracking tracking = OrderTracking.builder()
                .updatedBy("ADMIN")
                .updatedTime(LocalDateTime.now())
                .ordersId(order)
                .stage("Refund Completed")
                .description("COD refund sent via " + refundMethod)
                .build();
        trackingRepo.save(tracking);
    }

    // ──────────────────────────────────────────────────────────────
    // HELPERS
    // ──────────────────────────────────────────────────────────────

    /** Adds quantities back to product stock */
    private void restockItems(Orders order) {
        for (OrderItems item : order.getItems()) {
            Products product = item.getProdId();
            product.setStock(product.getStock() + item.getQuantity());
            prodRepo.save(product);
        }
    }

    public void deleteCategoryById(int catId) {
        cateRepo.deleteById(catId);
    }

    public void deleteProdById(int prodId) {
        prodRepo.deleteById(prodId);
    }

    public Products patchProduct(int id, ProductDto req) {
        Products p = prodRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (req.getTitle() != null)       p.setTitle(req.getTitle());
        if (req.getDescription() != null) p.setDescription(req.getDescription());
        if (req.getPrice() != 0)          p.setPrice(req.getPrice());
        if (req.getStock() != 0)          p.setStock(req.getStock());
        if (req.getImageURL() != null)    p.setImageURL(req.getImageURL());
        if (req.getCatId() != 0) {
            Categories c = cateRepo.findById(req.getCatId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
            p.setCategories(c);
        }

        return prodRepo.save(p);
    }
}