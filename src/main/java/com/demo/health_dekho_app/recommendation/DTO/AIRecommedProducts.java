package com.demo.health_dekho_app.recommendation.DTO;

public record AIRecommedProducts(
    Long productId,
    String RecommendationReason,
    String suitability,
    Integer rankOrder
) {}
