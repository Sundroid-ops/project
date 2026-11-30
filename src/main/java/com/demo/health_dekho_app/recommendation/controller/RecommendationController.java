package com.demo.health_dekho_app.recommendation.controller;

import com.demo.health_dekho_app.recommendation.DTO.RecommendationRequest;
import com.demo.health_dekho_app.recommendation.DTO.RecommendedProducts;
import com.demo.health_dekho_app.recommendation.service.RecommendationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(
            RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping("/recommendation")
    public ResponseEntity<RecommendedProducts> getRecommendations(
            @Valid @RequestBody RecommendationRequest request) {

        RecommendedProducts response =
                recommendationService.getRecommendations(request);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }
}