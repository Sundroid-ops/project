package com.demo.health_dekho_app.recommendation.DTO;

import java.math.BigDecimal;

import com.demo.health_dekho_app.entity.enums.PremiumFrequency;

public record RecommendedResponse(
        Long productId,
        String productCode,
        String policyName,
        String policyType,
        Integer policyTermYears,
        BigDecimal sumInsured,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        String recommendationReason,
        String suitability,
        Integer rankOrder
) {}
