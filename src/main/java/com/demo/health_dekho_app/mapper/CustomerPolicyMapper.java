package com.demo.health_dekho_app.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.demo.health_dekho_app.DTO.CustomerPolicyResponse;
import com.demo.health_dekho_app.entity.CustomerEntity;
import com.demo.health_dekho_app.entity.CustomerPolicyEntity;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;

@Mapper (componentModel = "spring")
public interface CustomerPolicyMapper {
    
    @Mapping(target = "policyId", ignore = true)
    @Mapping(target = "policyNumber", source = "policyNumber")
    @Mapping(target = "customer", source = "customer")
    @Mapping(target = "product", source = "product")
    @Mapping(target = "startDate", source = "startDate")
    @Mapping(target = "maturityDate", source = "maturityDate")
    @Mapping(target = "premiumFrequency", source = "premiumFrequency")
    @Mapping(target = "premiumAmount", source = "premiumAmount")
    @Mapping(target = "sumInsured", source = "sumInsured")
    @Mapping(target = "totalPremiumPayable", source = "totalPremiumPayable")
    @Mapping(target = "status", constant = "ACTIVE")
    @Mapping(target = "installments", ignore = true)
    CustomerPolicyEntity toEntity(
            String policyNumber,
            CustomerEntity customer,
            InsuranceProductEntity product,
            LocalDate startDate,
            LocalDate maturityDate,
            String premiumFrequency,
            BigDecimal premiumAmount,
            BigDecimal sumInsured,
            BigDecimal totalPremiumPayable
    );

    @Mapping(target = "policyName", source = "product.policyName")
    @Mapping(target = "policyType", source = "product.policyType")
    @Mapping(target = "termMonths", source = "product.termMonths")
    CustomerPolicyResponse toCustomerPolicyResponse(CustomerPolicyEntity customerPolicyEntity);
}
