package com.demo.health_dekho_app.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.demo.health_dekho_app.DTO.PremiumPaymentResponse;
import com.demo.health_dekho_app.entity.PremiumInstallmentEntity;
import com.demo.health_dekho_app.entity.PremiumPaymentEntity;
import com.demo.health_dekho_app.entity.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PremiumPaymentMapper{

    @Mapping(target = "paymentId", ignore = true)
    @Mapping(target = "installment", source = "installment")
    @Mapping(target = "transactionReference", source = "transactionReference")
    @Mapping(target = "paymentDate", source = "paymentDate")
    @Mapping(target = "amountPaid", source = "amountPaid")
    @Mapping(target = "penaltyAmount", constant = "0")
    @Mapping(target = "paymentMethod", source = "paymentMethod")
    @Mapping(target = "createdAt", ignore = true)
    PremiumPaymentEntity toEntity(
            PremiumInstallmentEntity installment,
            String transactionReference,
            OffsetDateTime paymentDate,
            BigDecimal amountPaid,
            PaymentMethod paymentMethod
    );

    @Mapping(target = "installmentNumber",
             source = "installment.installmentNumber")

    @Mapping(target = "scheduledAmount",
             source = "installment.scheduledAmount")

    @Mapping(target = "paymentStatus",
             source = "installment.paymentStatus")

    @Mapping(target = "policyId",
             source = "installment.policy.policyId")

    @Mapping(target = "policyNumber",
             source = "installment.policy.policyNumber")

    @Mapping(target = "policyName",
             source = "installment.policy.product.policyName")

    @Mapping(target = "policyType",
             source = "installment.policy.product.policyType")

    PremiumPaymentResponse toResponse(PremiumPaymentEntity entity);

    List<PremiumPaymentResponse> toResponseList(
            List<PremiumPaymentEntity> entities
    );
}
