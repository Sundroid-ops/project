package com.demo.health_dekho_app.recommendation.tools;

import com.demo.health_dekho_app.DTO.AvailableProductResponse;
import com.demo.health_dekho_app.auth.Service.CurrentUserService;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;
import com.demo.health_dekho_app.recommendation.mapper.AvailableProductMapper;
import com.demo.health_dekho_app.repository.InsuranceProductRepository;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AvailableProductsTool {

    private final InsuranceProductRepository insuranceProductRepository;
    private final CurrentUserService currentUserService;
    private final AvailableProductMapper availableProductMapper;

    public AvailableProductsTool(
            InsuranceProductRepository insuranceProductRepository,
            CurrentUserService currentUserService,
            AvailableProductMapper availableProductMapper) {

        this.insuranceProductRepository = insuranceProductRepository;
        this.currentUserService = currentUserService;
        this.availableProductMapper = availableProductMapper;
    }

    @Tool(description = """
        Fetch available insurance products from the database.

        Provide the customer's age, insurance type and preferred policy term.
        Use null for policyType or policyTermYears when the corresponding
        customer preference is unspecified.

        Start with page 0 and fetch up to 10 products per call.
        Use subsequent pages when more suitable products are needed.
        Maximum 3 calls per recommendation request.
    """)
    public List<AvailableProductResponse> getAvailableProducts(

            @ToolParam(description = "Calculated customer age")
            Integer age,

            @ToolParam(description = "Insurance type, e.g. HEALTH, LIFE, MOTOR")
            String policyType,

            @ToolParam(description = "Preferred policy term in years")
            Integer policyTermYears,

            @ToolParam(description = "Zero-based page number")
            int pageNumber,

            @ToolParam(description = "Number of products to fetch, maximum 10")
            int pageSize
    ) {

        pageSize = Math.min(Math.max(pageSize, 1), 10);
        pageNumber = Math.max(pageNumber, 0);

        Page<InsuranceProductEntity> products =
                insuranceProductRepository.findEligibleProductsByFilter(
                        policyType,
                        policyTermYears,
                        age,
                        currentUserService.getCurrentCustomerId(),
                        PageRequest.of(pageNumber, pageSize)
                );

        return availableProductMapper.toResponseList(
                products.getContent()
        );
    }
}