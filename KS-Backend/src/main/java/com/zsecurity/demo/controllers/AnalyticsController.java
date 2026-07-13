package com.zsecurity.demo.controllers;

import com.zsecurity.demo.dtos.AnalyticsCategoryDTO;
import com.zsecurity.demo.dtos.AnalyticsResponseDTO;
import com.zsecurity.demo.services.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    @GetMapping("/trending-categories")
    public List<AnalyticsCategoryDTO> trendingCategories(
            @RequestParam(defaultValue = "5") int limit) {
        return analyticsService.getTrendingCategories(limit);
    }

    @GetMapping("/trending-products")
    public List<AnalyticsResponseDTO> trendingProducts(
            @RequestParam(defaultValue = "5") int limit) {
        return analyticsService.getTrendingProducts(limit);
    }

    @GetMapping("/most-bought")
    public List<AnalyticsResponseDTO> mostBought(
            @RequestParam(defaultValue = "5") int limit) {
        return analyticsService.getMostBought(limit);
    }

    @GetMapping("/buy-again/{userId}")
    public List<AnalyticsResponseDTO> buyAgain(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "5") int limit) {
        return analyticsService.getBuyAgain(userId, limit);
    }
}