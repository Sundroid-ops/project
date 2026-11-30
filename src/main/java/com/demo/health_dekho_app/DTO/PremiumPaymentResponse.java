package com.demo.health_dekho_app.DTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record PremiumPaymentResponse(

        Long paymentId,
        String receiptNumber,
        String transactionReference,
        LocalDate paymentDate,

        BigDecimal premiumPaid,
        BigDecimal penaltyPaid,
        String paymentMethod,
        OffsetDateTime createdAt,

        Integer installmentNumber,
        BigDecimal premiumAmount,
        String paymentStatus,

        Long policyId,
        String policyNumber,
        String policyName,
        String policyType

) {}