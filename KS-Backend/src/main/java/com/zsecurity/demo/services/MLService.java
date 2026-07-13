package com.zsecurity.demo.services;

import com.zsecurity.demo.entity.Products;
import com.zsecurity.demo.repositories.OrderRepo;

import com.zsecurity.demo.repositories.ProdRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MLService {

    @Autowired
    private OrderRepo orderRepository;

    @Autowired
    private ProdRepo productRepository;

    private final WebClient webClient =
            WebClient.builder()
                    .baseUrl("http://localhost:8000")
                    .build();

    // ------------------------------
    // APRIORI
    // ------------------------------
    public List<Products> getRecommendation(String product) {
        List<Object[]> rows = orderRepository.fetchOrderProducts();
        Map<Long, List<String>> grouped = new HashMap<>();
        for (Object[] row : rows) {
            Long orderId = ((Number) row[0]).longValue();
            String productName = (String) row[1];
            grouped
                    .computeIfAbsent(orderId, k -> new ArrayList<>())
                    .add(productName.toLowerCase());
        }
        List<List<String>> transactions = new ArrayList<>(grouped.values());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("transactions", transactions);
        requestBody.put("product", product.toLowerCase());

        // Step 1: Get recommendation response from Python
        Map<String, Object> response = webClient.post()
                .uri("/recommend")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                .block();

        // Step 2: Extract recommended item names
        List<String> recommendedNames = (List<String>) response.get("recommended_items");

        if (recommendedNames == null || recommendedNames.isEmpty()) {
            return Collections.emptyList();
        }

        // Step 3: Fetch full product details from DB by name
        return recommendedNames.stream()
                .map(name -> productRepository.findByTitleIgnoreCase(name))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    // ------------------------------
    // SIMILAR PRODUCTS
    // ------------------------------
    public String getSimilarProducts(int productId) {

        Products products = productRepository.findById(productId).orElseThrow(()->new RuntimeException(""));


        List<Products> allProducts = productRepository.findByCategories_Id(products.getCategories().getId());

        System.out.println(allProducts);
        List<Map<String, Object>> productList = allProducts.stream()

                .map(p -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", p.getId());
                    map.put("title", p.getTitle());
                    map.put("description", p.getDescription());
                    map.put("price", p.getPrice());
                    map.put("stock", p.getStock());
                    map.put("imageURL", p.getImageURL());
                    map.put("category_id", p.getCategories().getId());

                    return map;
                })
                .toList();

        System.out.println(productList);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("product_id", productId);
        requestBody.put("products", productList);

        return webClient.post()
                .uri("/similar-products")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }



    public String getSmartBundles() {

        List<Object[]> rows = orderRepository.fetchOrderProducts();

        Map<Long, List<String>> grouped = new HashMap<>();

        for (Object[] row : rows) {
            Long orderId = ((Number) row[0]).longValue();
            String productName = (String) row[1];

            grouped
                    .computeIfAbsent(orderId, k -> new ArrayList<>())
                    .add(productName.toLowerCase());
        }

        List<List<String>> transactions =
                new ArrayList<>(grouped.values());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("transactions", transactions);

        return webClient.post()
                .uri("/bundles")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class)
                .block();
    }
}