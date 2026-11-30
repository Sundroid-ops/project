package com.demo.health_dekho_app.mapper;

import com.demo.health_dekho_app.DTO.CustomerPolicyResponse;
import com.demo.health_dekho_app.entity.CustomerEntity;
import com.demo.health_dekho_app.entity.CustomerPolicyEntity;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;
import com.demo.health_dekho_app.entity.enums.PremiumFrequency;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.time.LocalDate;

@Mapper(componentModel = "spring")
public interface CustomerPolicyMapper {

    @Mapping(target = "policyId", ignore = true)
    @Mapping(target = "policyNumber", source = "policyNumber")
    @Mapping(target = "customer", source = "customer")
    @Mapping(target = "product", source = "product")
    @Mapping(target = "policyStartDate", source = "startDate")
    @Mapping(target = "policyMaturityDate", source = "maturityDate")
    @Mapping(target = "policyTermYears", source = "policyTermYears")
    @Mapping(target = "premiumFrequency", source = "premiumFrequency")
    @Mapping(target = "premiumAmount", source = "premiumAmount")
    @Mapping(target = "sumInsured", source = "sumInsured")
    @Mapping(target = "totalPremiumPayable", source = "totalPremiumPayable")
    @Mapping(target = "policyStatus", constant = "ACTIVE")
    @Mapping(target = "createdAt", ignore = true)
    CustomerPolicyEntity toEntity(
            String policyNumber,
            CustomerEntity customer,
            InsuranceProductEntity product,
            LocalDate startDate,
            LocalDate maturityDate,
            Integer policyTermYears,
            PremiumFrequency premiumFrequency,
            BigDecimal premiumAmount,
            BigDecimal sumInsured,
            BigDecimal totalPremiumPayable
    );

    @Mapping(target = "policyName", source = "product.policyName")
    @Mapping(target = "policyType", source = "product.policyType")
    @Mapping (target = "policyTermYears", source = "product.policyTermYears")
    CustomerPolicyResponse toCustomerPolicyResponse(
            CustomerPolicyEntity customerPolicyEntity
    );
}