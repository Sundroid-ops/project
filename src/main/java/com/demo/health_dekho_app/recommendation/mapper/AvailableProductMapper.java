package com.demo.health_dekho_app.recommendation.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.demo.health_dekho_app.DTO.AvailableProductResponse;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;

@Mapper(componentModel = "spring")
public interface AvailableProductMapper {

    @Mapping(target = "productId", source = "productId")
    @Mapping(target = "productCode", source = "productCode")
    @Mapping(target = "policyName", source = "policyName")
    @Mapping(target = "policyType", source = "policyType")
    @Mapping(target = "policyTermYears", source = "policyTermYears")
    @Mapping(target = "premiumFrequency", source = "premiumFrequency")
    @Mapping(target = "premiumAmount", source = "premiumAmount")
    @Mapping(target = "sumInsured", source = "sumInsured")
    AvailableProductResponse toResponse(InsuranceProductEntity entity);

    List<AvailableProductResponse> toResponseList(
            List<InsuranceProductEntity> entities);
}