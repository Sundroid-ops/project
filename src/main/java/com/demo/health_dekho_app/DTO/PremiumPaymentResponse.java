package com.demo.health_dekho_app.DTO;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PremiumPaymentResponse(
        Long paymentId,
        String transactionReference,
        OffsetDateTime paymentDate,
        BigDecimal amountPaid,
        BigDecimal penaltyAmount,
        String paymentMethod,
        OffsetDateTime createdAt,

        Integer installmentNumber,
        BigDecimal scheduledAmount,
        String paymentStatus,

        Long policyId,
        String policyNumber,
        String policyName,
        String policyType
) {}