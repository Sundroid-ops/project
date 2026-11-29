package com.demo.health_dekho_app.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.demo.health_dekho_app.entity.PremiumInstallmentEntity;
import com.demo.health_dekho_app.entity.PremiumPaymentEntity;
import com.demo.health_dekho_app.entity.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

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
}
