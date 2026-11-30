package com.demo.health_dekho_app.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.demo.health_dekho_app.entity.enums.PremiumFrequency;

public record RegistrationDetailsResponse(
    Long productId,
    String productCode,
    String policyName,
    String policyType,
    Integer PolicyTermYears,
    PremiumFrequency premiumFrequency,
    BigDecimal premiumAmount,
    BigDecimal sumInsured,

    Integer minEntryAge,
    Integer maxEntryAge,

    String customerName,
    LocalDate dateOfBirth,
    String phone
) {}