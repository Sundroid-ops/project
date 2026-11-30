package com.demo.health_dekho_app.recommendation.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.demo.health_dekho_app.recommendation.DTO.RecommendedResponse;
import com.demo.health_dekho_app.recommendation.entity.AIRecommendationItemEntity;

@Mapper(componentModel = "spring")
public interface AIRecommendationMapper {

    @Mapping(target = "productId", source = "entity.product.productId")
    @Mapping(target = "productCode", source = "entity.product.productCode")
    @Mapping(target = "policyName", source = "entity.product.policyName")
    @Mapping(target = "policyType", source = "entity.product.policyType")
    @Mapping(target = "policyTermYears", source = "entity.product.policyTermYears")
    @Mapping(target = "sumInsured", source = "entity.product.sumInsured")
    @Mapping(target = "premiumFrequency", source = "entity.product.premiumFrequency")
    @Mapping(target = "premiumAmount", source = "entity.product.premiumAmount")
    @Mapping(target = "recommendationReason", source = "entity.recommendationReason")
    @Mapping(target = "suitability", source = "entity.suitability")
    @Mapping(target = "rankOrder", source = "rankOrder")
    RecommendedResponse toResponse(
            AIRecommendationItemEntity entity,
            Integer rankOrder
    );
}