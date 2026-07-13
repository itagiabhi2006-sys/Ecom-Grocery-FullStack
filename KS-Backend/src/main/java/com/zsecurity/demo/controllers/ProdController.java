package com.zsecurity.demo.controllers;

import com.zsecurity.demo.dtos.ResponseOrderDetails;
import com.zsecurity.demo.entity.*;
import com.zsecurity.demo.services.ProdServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;
import static org.springframework.http.HttpStatus.OK;

@RestController
public class ProdController {

    @Autowired
    ProdServices services;

    @GetMapping("/products")
    public ResponseEntity<List<Products>> getAllProducts(){
        return new ResponseEntity<>(services.getAllProducts(),OK);
    }

    @GetMapping("/categories")
    public ResponseEntity<List<Categories>> getAllCategories(){
        return new ResponseEntity<>(services.getAllCategories(),OK);
    }

    @PostMapping("/add-product")
    public ResponseEntity<Products> addProduct(@RequestBody Products products){
        return new ResponseEntity<>(services.addProduct(products),CREATED);
    }

    @PostMapping("/create-order")
    public ResponseEntity<String> createOrder(@RequestBody OrderFullDetails orderFullDetails){
        return new ResponseEntity<>(services.createOrder(orderFullDetails),CREATED);
    }

    @PostMapping("/add-cate")
    public ResponseEntity<Categories> addCategories(@RequestBody Categories categories){
        return new ResponseEntity<>(services.addCategories(categories),CREATED);
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<Products> getProductById(@PathVariable int id) {
        return new ResponseEntity<>(services.getProductById(id), HttpStatus.OK);
    }

    @PostMapping("/add-user")
    public ResponseEntity<Users> addUser(@RequestBody Users users){
        return new ResponseEntity<>(services.addUser(users),CREATED);
    }

    @PutMapping("/assign-product-to-Category/{pid}/{cid}")
    public ResponseEntity<Products> assignCategoryToProduct(@PathVariable int pid,@PathVariable int cid){
        return new ResponseEntity<>(services.assignCategoryToProduct(pid,cid),OK);
    }

    @PutMapping("/placeOrder/{userId}/{orderId}")
    public ResponseEntity<Orders> placeOrder(@PathVariable int userId, @PathVariable int orderId){
        return new ResponseEntity<>(services.placeOrder(userId,orderId),OK);
    }

    @GetMapping("/categories/{id}/products")
    public List<Products> getAllProductsBelongsTocategory(@PathVariable int id){
        return services.getAllProductsBelongsTOcategory(id);

    }

    @GetMapping("/products/search")
    public List<Products> searchProducts(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String sort
    ) {
        return services.searchProducts(q, minPrice, maxPrice, sort);
    }

    @GetMapping("/order-details")
    public List<ResponseOrderDetails> getOrderDetails(){
        Users users = null;
        return services.getOrderDetails(users);

    }
    @GetMapping("/cancel-order/{orderId}")
    public void cancelOrder(@PathVariable int orderId){
        services.cancelOrder(orderId);
    }

    @GetMapping("/get-order-status/{orderID}")
    public List<TrackDto> getOrderStatusTracking(@PathVariable int orderID){
        return services.getOrderStatusTracking(orderID);
    }



    @GetMapping("/get-cart-details/{userId}")
    public List<Cart> getCartItems(@PathVariable int userId) {
        return services.getCartItems(userId);
    }

 
    @PostMapping("/add-to-cart/{userId}")
    public void addItemToCart(@RequestBody List<Cart> cartList, @PathVariable int userId) {
        services.addItemToCart(cartList, userId);
    }

    @DeleteMapping("/remove-from-cart/{cartID}")
    public void removeFromCart(@PathVariable int cartID) {
        services.removeFromCart(cartID);
    }


    @PostMapping("/update-cart-item/{cartId}/{quantity}")
    public void updateCart(@PathVariable int cartId,@PathVariable int quantity) {
        services.updateCart(cartId, quantity);
    }

    @GetMapping("/user-address-details/{userId}")
    public List<SavedAddress> getUserAddressSaved(@PathVariable int userId){
        return services.getUserAddressSaved(userId);
    }

    @DeleteMapping("/user-address-delete/{addressId}")
    public void deleteSavedAddress(@PathVariable int addressId){
         services.deleteSavedAddress(addressId);
    }

    @PostMapping("/user-address-update/{addressId}")
    public SavedAddress updateSavedAddress(@RequestBody SavedAddress userAddressDetails,@PathVariable int addressId){
        return services.updateSavedAddress(userAddressDetails,addressId);
    }

    @PostMapping("/add-address")
    public SavedAddress addAddress(@RequestBody SavedAddress savedAddress){
        return services.addAddress(savedAddress);
    }


    @GetMapping("/ordered-user-details/{orderId}")
    public UserAddressDetails orderedUserDetails(@PathVariable int orderId){
        return services.orderedUserDetails(orderId);
    }



    @GetMapping("update-track-record/{orderId}/{desc}")
    public void updateTrackRecord(@PathVariable int orderId,@PathVariable String desc){
        services.updateTrackRecord(orderId,desc);
    }


    @DeleteMapping("delete-cate/{catId}")
    public String deleteCateById(@PathVariable int catId){
        return services.deleteCategory(catId);
    }

    @DeleteMapping("delete-cates/{catId}")
    public String deleteProd(@PathVariable int catId){
        return services.deleteProd(catId);
    }


    @PostMapping("/update-prod-update/{prodId}")
    public String updateProd(@PathVariable int prodId,@RequestBody ProductDto productDto){
        return services.updateProd(prodId,productDto);
    }




}
