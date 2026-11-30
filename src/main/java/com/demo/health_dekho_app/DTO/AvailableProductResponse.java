package com.demo.health_dekho_app.DTO;

import java.math.BigDecimal;
import com.demo.health_dekho_app.entity.enums.PremiumFrequency;

public record AvailableProductResponse(
        Long productId,
        String productCode,
        String policyName,
        String policyType,
        Integer minEntryAge,
        Integer maxEntryAge,
        Integer policyTermYears,
        BigDecimal sumInsured,
        PremiumFrequency premiumFrequency,
        BigDecimal premiumAmount,
        Boolean active
) {}
