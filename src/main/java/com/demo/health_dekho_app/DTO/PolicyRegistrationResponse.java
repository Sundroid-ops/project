package com.demo.health_dekho_app.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.demo.health_dekho_app.entity.enums.PolicyStatus;
import com.demo.health_dekho_app.entity.enums.PremiumFrequency;

public record PolicyRegistrationResponse(

        Long policyId,
        String policyNumber,
        String policyName,
        String policyType,

        LocalDate policyStartDate,
        LocalDate policyMaturityDate,

        Integer policyTermYears,
        PremiumFrequency premiumFrequency,

        BigDecimal premiumAmount,
        BigDecimal totalPremiumPayable,
        BigDecimal sumInsured,

        BigDecimal amountPaid,
        BigDecimal penaltyAmount,
        String paymentStatus,

        PolicyStatus policyStatus,
        String paymentMethod

) {}