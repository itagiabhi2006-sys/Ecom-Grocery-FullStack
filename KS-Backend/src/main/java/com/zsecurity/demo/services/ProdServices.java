package com.zsecurity.demo.services;

import com.zsecurity.demo.dtos.ProductQuantityResponse;
import com.zsecurity.demo.dtos.ResponseOrderDetails;
import com.zsecurity.demo.entity.*;
import com.zsecurity.demo.repositories.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service

public class ProdServices   {

    @Autowired
    ProdRepo prodRepo;

    @Autowired
    CartRepository cartRepo;

    @Autowired
    CateRepo cateRepo;

    @Autowired
    OrderRepo orderRepo;

    @Autowired
    UserRepo userRepo;

    @Autowired
    OrderItemRepo orderItemRepo;

    @Autowired
    TrackingRepo trackingRepo;

    @Autowired
    UserAddressRepo userAddressRepo;

    @Autowired
    SavedAdressRepo savedAdressRepo;

    @Autowired
    EmailService emailService;




    public List<Products> getAllProducts() {
        return prodRepo.findAll();
    }


    public List<Categories> getAllCategories() {
        return cateRepo.findAll();
    }


    public Products getProductById(int id) {
        return prodRepo.findById(id)
                .orElseThrow(()->new RuntimeException("Product not found"));
    }


//    public String createOrder(OrderFullDetails orderFullDetails) {
//
//        List<OrderDto> orders = orderFullDetails.getOrderDtoList();
//        Users users1  = (Users) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//        userAddressRepo.save(orderFullDetails.getUserAddressDetails());
//        SavedAddress savedAddress = SavedAddress.builder()
//                .address(orderFullDetails.getUserAddressDetails().getAddress())
//                .phone(orderFullDetails.getUserAddressDetails().getPhone())
//                .city(orderFullDetails.getUserAddressDetails().getCity())
//                .phone(orderFullDetails.getUserAddressDetails().getPhone())
//                .pincode(orderFullDetails.getUserAddressDetails().getPincode())
//                .fullName(orderFullDetails.getUserAddressDetails().getFullName())
//                .userId(users1.getId())
//                .build();
//        if (!savedAdressRepo.existsByFullName(orderFullDetails.getUserAddressDetails().getFullName())){
//            savedAdressRepo.save(savedAddress);
//        }
//
//        try {
//            double totalSum = 0.0;
//            for(OrderDto orderDto : orders){
//                totalSum += orderDto.getPrice() * orderDto.getQty();
//            }
//            Users users  = (Users) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//            Orders orders1 = Orders.builder().status("Ordered").userId(users).totalPrice(totalSum)
//                            .userAddressDetails(orderFullDetails.getUserAddressDetails()).build();
//            orderRepo.save(orders1);
//
//           List<OrderItems> orderItems = List.of();
//            for(OrderDto orderDto : orders){
//                Products products = prodRepo.findById(orderDto.getId()).orElseThrow();
//                OrderItems orderItems1 = OrderItems.builder()
//                        .prodId(products)
//                        .price(orderDto.getPrice() *  orderDto.getQty())
//                        .quantity(orderDto.getQty())
//                        .orderId(orders1)
//                        .build();
//                orderItemRepo.save(orderItems1);
//                products.setStock(products.getStock() - orderDto.getQty());
//                prodRepo.save(products);
//            }
//            OrderTracking orderTracking = OrderTracking.builder()
//                    .ordersId(orders1)
//                    .stage(orders1.getStatus())
//                    .updatedBy("USER").build();
//            trackingRepo.save(orderTracking);
//            cartRepo.deleteAll();
//
//
//
//
//        }catch (Exception e){
//            throw new RuntimeException(e.getMessage());
//        }
//      //  emailService.emailGenerate(us);
//        return "Sucessfully done";
//
//    }

    public String createOrder(OrderFullDetails orderFullDetails) {

        List<OrderDto> orders = orderFullDetails.getOrderDtoList();
        Users currentUser = (Users) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        // Save user address if not exists
        userAddressRepo.save(orderFullDetails.getUserAddressDetails());

        SavedAddress savedAddress = SavedAddress.builder()
                .address(orderFullDetails.getUserAddressDetails().getAddress())
                .phone(orderFullDetails.getUserAddressDetails().getPhone())
                .city(orderFullDetails.getUserAddressDetails().getCity())
                .pincode(orderFullDetails.getUserAddressDetails().getPincode())
                .fullName(orderFullDetails.getUserAddressDetails().getFullName())
                .userId(currentUser.getId())
                .build();

        if (!savedAdressRepo.existsByFullName(orderFullDetails.getUserAddressDetails().getFullName())) {
            savedAdressRepo.save(savedAddress);
        }

        try {
            double totalSum = 0.0;
            for (OrderDto orderDto : orders) {
                totalSum += orderDto.getPrice() * orderDto.getQty();
            }

            if (totalSum < 100) {
                throw new RuntimeException("Minimum order amount should be 100");
            }

            // Extract payment details if present
            String paymentMethod = orderFullDetails.getPaymentMethod();
            String paymentStatus = "PENDING"; // default
            String razorpayOrderId = null;
            String razorpayPaymentId = null;
            String razorpaySignature = null;

            if (orderFullDetails.getPaymentDetails() != null) {
                Map<String, String> details = orderFullDetails.getPaymentDetails();
                razorpayOrderId = details.get("razorpay_order_id");
                razorpayPaymentId = details.get("razorpay_payment_id");
                razorpaySignature = details.get("razorpay_signature");
                paymentStatus = "COMPLETED";
            }

            // Save Order
            Orders order = Orders.builder()
                    .status("Ordered")
                    .userId(currentUser)
                    .totalPrice(totalSum)
                    .userAddressDetails(orderFullDetails.getUserAddressDetails())
                    .paymentMethod(paymentMethod)
                    .paymentStatus(paymentStatus)
                    .razorpayOrderId(razorpayOrderId)
                    .razorpayPaymentId(razorpayPaymentId)
                    .razorpaySignature(razorpaySignature)
                    .build();

            orderRepo.save(order);

            // Save Order Items
            for (OrderDto orderDto : orders) {
                Products product = prodRepo.findById(orderDto.getId()).orElseThrow();

                OrderItems orderItem = OrderItems.builder()
                        .prodId(product)
                        .price(orderDto.getPrice() * orderDto.getQty())
                        .quantity(orderDto.getQty())
                        .orderId(order)
                        .build();

                orderItemRepo.save(orderItem);

                // Update product stock
                product.setStock(product.getStock() - orderDto.getQty());
                prodRepo.save(product);
            }

            // Track Order
            OrderTracking orderTracking = OrderTracking.builder()
                    .ordersId(order)
                    .stage(order.getStatus())
                    .updatedBy("USER")
                    .build();

            trackingRepo.save(orderTracking);

            // Clear cart
            cartRepo.deleteAll();

        } catch (Exception e) {
            throw new RuntimeException("Failed to create order: " + e.getMessage());
        }

        return "Successfully done";
    }





    public Products addProduct(Products products) {
        return prodRepo.save(products);
    }


    public Categories addCategories(Categories categories) {
        return cateRepo.save(categories);
    }


    public Users addUser(Users users) {
        return userRepo.save(users);
    }

    public Products assignCategoryToProduct(int pid, int cid) {
        Categories categories = cateRepo.findById(cid).orElseThrow(()->new RuntimeException("Category with id not found"));
        Products products = prodRepo.findById(pid).orElseThrow(()->new RuntimeException("Product with id not found"));
        products.setCategories(categories);
        return prodRepo.save(products);
    }

    public Orders placeOrder(long userId, int orderId) {
        Users users = userRepo.findById(userId).orElseThrow(()->new RuntimeException("User with id not found"));
        Orders orders = orderRepo.findById(orderId).orElseThrow(()->new RuntimeException("Order with id not found"));
        orders.setUserId(users);
        return orderRepo.save(orders);
    }

    public List<Products> getAllProductsBelongsTOcategory(int id) {
        Categories categories = cateRepo.findById(id).orElseThrow();
        return categories.getProducts();
    }

    public List<Products> searchProducts(String q, Double minPrice, Double maxPrice, String sort) {
        List<Products> products = List.of();

        if (q != null && !q.isEmpty()) {
            products = prodRepo.findAll();
            String lowerQ = q.toLowerCase();
            products = products.stream()
                    .filter(p -> p.getTitle().toLowerCase().contains(lowerQ))
                    .toList();
        }

        if (minPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() >= minPrice)
                    .toList();
        }
        if (maxPrice != null) {
            products = products.stream()
                    .filter(p -> p.getPrice() <= maxPrice)
                    .toList();
        }

        if (sort != null) {
            switch (sort) {
                case "price_asc":
                    products = products.stream()
                            .sorted(Comparator.comparing(Products::getPrice))
                            .toList();
                    break;
                case "price_desc":
                    products = products.stream()
                            .sorted(Comparator.comparing(Products::getPrice).reversed())
                            .toList();
                    break;
                default:

            }
        }

        return products;
    }


    public List<ResponseOrderDetails> getOrderDetails(Users userss) {

        Users users = (Users) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        List<ResponseOrderDetails> responseOrderDetails = new ArrayList<>();
        List<Orders> ordersList = null;
        if(users.getRoles().name().equals("ADMIN")){
            ordersList = orderRepo.findByUserId(userss);
        }else {
             ordersList = orderRepo.findByUserId(users);
        }

        for (Orders order : ordersList) {
            List<OrderItems> orderItems = orderItemRepo.findByOrderId(order);

            List<ProductQuantityResponse> productList = new ArrayList<>();

            for (OrderItems item : orderItems) {
                Products product = item.getProdId();
                productList.add(
                        ProductQuantityResponse.builder()
                                .productId(product.getId())
                                .productName(product.getTitle())
                                .productImage(product.getImageURL())
                                .quantity(item.getQuantity())
                                .price(item.getPrice())
                                .build()
                );
            }

            ResponseOrderDetails orderDetails = ResponseOrderDetails.builder()
                    .orderId(order.getId())
                    .timeOfOrder(order.getOrderedAt())
                    .totalPrice(order.getTotalPrice())
                    .productList(productList)
                    .status(order.getStatus())
                    .build();

            responseOrderDetails.add(orderDetails);
        }

        return responseOrderDetails;
    }

    public void cancelOrder(int orderId) {
        Orders orders = orderRepo.findById(orderId).orElseThrow();
        orders.setStatus("Canceled");
        List<OrderTracking> orderTrackings = trackingRepo.findByOrdersId(orders);
        for(OrderTracking orderTracking : orderTrackings){
            List<OrderItems> orderItems = orderTracking.getOrdersId().getItems();
            for(OrderItems orderItem : orderItems ){
               Products products = orderItem.getProdId();
               products.setStock(orderItem.getProdId().getStock() + orderItem.getQuantity());
                prodRepo.save(products);
            }
        }
        orderRepo.save(orders);

    }


    public List<TrackDto> getOrderStatusTracking(int orderID) {
        Orders orders = orderRepo.findById(orderID).orElseThrow();
        List<OrderTracking> orderTrackings=  trackingRepo.findByOrdersId(orders);

        List<TrackDto> trackDtos = new ArrayList<>();
        for(OrderTracking orderTracking : orderTrackings){
            TrackDto trackDto = TrackDto.builder().orderId(orderTracking.getOrdersId().getId()).Stage(orderTracking.getStage())
                    .updatedDate(orderTracking.getUpdatedTime())
                    .description(orderTracking.getDescription())
                    .build();
            trackDtos.add(trackDto);
        }

        return trackDtos;
    }


    public List<Cart> getCartItems(int userId) {
        Users user = userRepo.findById((long) userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return cartRepo.findByUserAndIsOrderedFalse(user);
    }


    public void addItemToCart(List<Cart> cartList, int userId) {
        Users user = userRepo.findById((long) userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        for (Cart incoming : cartList) {

            Cart existing = cartRepo.findByUserIdAndProductsId(userId, incoming.getProducts().getId());

            if (existing != null) {
                existing.setQuantity(existing.getQuantity() + incoming.getQuantity());
                cartRepo.save(existing);
            } else {
                incoming.setUser(user);
                incoming.setOrdered(false);
                cartRepo.save(incoming);
            }
        }
    }


    public void removeFromCart(int cartID) {
        cartRepo.deleteById(cartID);
    }

    public void updateCart(int cartId, int quantity) {
        Cart cart = cartRepo.findById(cartId).orElseThrow();
        cart.setQuantity(quantity);
        cart.setPrices(quantity * cart.getProducts().getPrice());
        cartRepo.save(cart);

    }

    public List<SavedAddress> getUserAddressSaved(int userId) {
        return savedAdressRepo.findByUserId(userId);

    }

    public void deleteSavedAddress(int addressId) {
        savedAdressRepo.deleteById(addressId);
    }

    public SavedAddress updateSavedAddress(SavedAddress userAddressDetails, int addressId) {
        SavedAddress userAddressDetails1 = savedAdressRepo.findById(addressId).orElseThrow();
        if(userAddressDetails1.getAddress() != null){
            userAddressDetails1.setAddress(userAddressDetails.getAddress());
        }
        if(userAddressDetails1.getCity() != null){
            userAddressDetails1.setCity(userAddressDetails.getCity());
        }
        if(userAddressDetails1.getPhone() != 0){
            userAddressDetails1.setPhone(userAddressDetails.getPhone());
        }
        if(userAddressDetails1.getPincode() != 0){
            userAddressDetails1.setPincode(userAddressDetails.getPincode());
        }
        if(userAddressDetails1.getFullName() != null){
            userAddressDetails1.setFullName(userAddressDetails.getFullName());
        }

        return savedAdressRepo.save(userAddressDetails1);
    }

    public SavedAddress addAddress(SavedAddress savedAddress) {
        return savedAdressRepo.save(savedAddress);
    }

    public UserAddressDetails orderedUserDetails(int orderId) {
        Orders orders  = orderRepo.findById(orderId).orElseThrow();
        return orders.getUserAddressDetails();
    }


    public void updateTrackRecord(int orderId,String desc) {
        Orders orders = orderRepo.findById(orderId).orElseThrow();
        OrderTracking orderTracking = trackingRepo.findByOrdersId(orders).getFirst();
        OrderTracking orderTracking1 = OrderTracking.builder().updatedBy("USER").updatedTime(LocalDateTime.now())
                .ordersId(orderRepo.findById(orderId).orElse(null))
                .stage("Return")
                .description(desc)
                .build();
        trackingRepo.save(orderTracking1);

        Orders orders1 = orderRepo.findById(orderId).orElseThrow();
        orders1.setStatus("Return");
        orders1.setOrderedAt(LocalDateTime.now());
        orders1.setDescription(desc);
        orderRepo.save(orders1);

    }

    public String deleteCategory(int catId) {

        cateRepo.deleteById(catId);
        return "success";
    }


    public String updateProd(int prodId,ProductDto productDto) {
        Products products = prodRepo.findById(prodId).orElseThrow(()-> new RuntimeException());
        if(productDto.getStock() != 0){
            products.setStock(productDto.getStock());
        }
        if(productDto.getDescription() != null){
            products.setDescription(productDto.getDescription());
        }
        if(productDto.getTitle() != null){
            products.setTitle(productDto.getTitle());
        }
        if(productDto.getPrice() != 0){
            products.setPrice(productDto.getPrice());
        }
        if(productDto.getImageURL() != null){
            products.setImageURL(productDto.getImageURL());
        }

        prodRepo.save(products);

        return "done";


    }

    public String deleteProd(int catId) {
        prodRepo.deleteById(catId);
        return "sucess";
    }


}
