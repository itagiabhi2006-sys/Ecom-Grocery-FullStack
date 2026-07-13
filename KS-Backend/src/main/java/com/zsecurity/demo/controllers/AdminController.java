package com.zsecurity.demo.controllers;

import com.zsecurity.demo.dtos.CodRefundRequest;
import com.zsecurity.demo.dtos.OrderAdmin;
import com.zsecurity.demo.entity.*;
import com.zsecurity.demo.repositories.UserRepo;
import com.zsecurity.demo.services.AdminService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
public class AdminController {

    @Autowired
    AdminService adminService;

    @Autowired
    UserRepo userRepo;

    // ── AUTH ──────────────────────────────────────────────────────

    @PostMapping("/admin/login")
    public ResponseEntity<UserDTO> logIn(@Valid @RequestBody Users users, HttpServletResponse response) {
        return ResponseEntity.ok(adminService.logIn(users, response));
    }

    // ── PRODUCTS / CATEGORIES ─────────────────────────────────────

    @GetMapping("/admin/get-products")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ShowProd>> getAllProducts() {
        List<Products> products = adminService.getAllProducts();
        List<ShowProd> showProdList = products.stream().map(p ->
                ShowProd.builder()
                        .price(p.getPrice())
                        .title(p.getTitle())
                        .description(p.getDescription())
                        .id(p.getId())
                        .stock(p.getStock())
                        .category(p.getCategories().getName())
                        .imageURL(p.getImageURL())
                        .build()
        ).toList();
        return new ResponseEntity<>(showProdList, OK);
    }

    @GetMapping("admin/get-categories")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Categories>> getAllCategories() {
        return new ResponseEntity<>(adminService.getAllCategories(), OK);
    }

    @PostMapping("admin/add-product")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Products> addProduct(@RequestBody ProductDto products) {
        return new ResponseEntity<>(adminService.addProduct(products), CREATED);
    }

    @PostMapping("admin/add-cate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Categories> addCategories(@RequestBody Categories categories) {
        return new ResponseEntity<>(adminService.addCategories(categories), CREATED);
    }

    @PatchMapping("/admin/product/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> patchProduct(@PathVariable int id, @RequestBody ProductDto req) {
        return ResponseEntity.ok(adminService.patchProduct(id, req));
    }

    // ── USERS ─────────────────────────────────────────────────────

    @DeleteMapping("admin/delete-user/{uid}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteUserById(@PathVariable int uid) {
        adminService.deleteUserById(uid);
    }

    @GetMapping("admin/users")
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserDTO> getAllUserReg() {
        return adminService.getAllUserReg();
    }

    @GetMapping("admin/users/disable/{email}")
    @PreAuthorize("hasRole('ADMIN')")
    public void disableUser(@PathVariable String email) {
        adminService.disableUser(email);
    }

    // ── ORDERS ────────────────────────────────────────────────────

    @GetMapping("admin/all-order-placed")
    @PreAuthorize("hasRole('ADMIN')")
    public List<OrderAdmin> getAllOrderPlaced() {
        return adminService.getAllOrderPlaced();
    }

    /**
     * Update order status + automatically handles all 3 refund scenarios:
     *   - COD + Canceled  → no refund (just restock)
     *   - COD + Returned  → flags refundStatus=REQUESTED, admin must pay manually
     *   - Online + Canceled or Returned → auto Razorpay refund
     */
    @GetMapping("admin/update-track-record/{orderId}/{stage}/{desc}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> updateTrackRecord(
            @PathVariable int orderId,
            @PathVariable String stage,
            @PathVariable String desc) {
        adminService.updateTrackRecord(orderId, stage, desc);
        return ResponseEntity.ok("Status updated to: " + stage);
    }

    /**
     * Scenario 2 only: after admin manually transfers COD refund money,
     * call this to record it as COMPLETED.
     *
     * Body: { refundMethod: "UPI" | "BANK", refundUpi: "...", bankAccount: "...", bankIfsc: "..." }
     */
    @PostMapping("admin/mark-cod-refund-complete/{orderId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> markCodRefundComplete(
            @PathVariable int orderId,
            @RequestBody CodRefundRequest req) {
        adminService.markCodRefundComplete(
                orderId,
                req.getRefundMethod(),
                req.getRefundUpi(),
                req.getBankAccount(),
                req.getBankIfsc()
        );
        return ResponseEntity.ok("COD refund marked as completed");
    }

    // ── HEARTBEAT ─────────────────────────────────────────────────

    @PostMapping("/heartbeat")
    public ResponseEntity<?> heartbeat() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Users user = userRepo.findByEmail(username).orElseThrow();
        user.setLastActiveAt(LocalDateTime.now());
        user.setIsActive(true);
        userRepo.save(user);
        return ResponseEntity.ok("updated");
    }
}