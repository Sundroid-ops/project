package com.demo.health_dekho_app.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyRegistrationResponse(

        Long policyId,
        String policyNumber,
        String policyName,
        String policyType,

        LocalDate startDate,
        LocalDate maturityDate,

        Integer termMonths,
        String premiumFrequency,

        BigDecimal premiumAmount,
        BigDecimal totalPremiumPayable,
        BigDecimal sumInsured,

        BigDecimal amountPaid,
        String paymentMethod,
        String paymentStatus,

        String policyStatus
) {}
