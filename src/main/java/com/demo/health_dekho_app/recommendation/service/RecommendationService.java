package com.demo.health_dekho_app.recommendation.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.health_dekho_app.auth.Service.CurrentUserService;
import com.demo.health_dekho_app.entity.CustomerEntity;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;
import com.demo.health_dekho_app.exception.CustomerNotFoundException;
import com.demo.health_dekho_app.recommendation.DTO.AIRecommedProducts;
import com.demo.health_dekho_app.recommendation.DTO.AIRecommendedProductsResponse;
import com.demo.health_dekho_app.recommendation.DTO.RecommendationRequest;
import com.demo.health_dekho_app.recommendation.DTO.RecommendedProducts;
import com.demo.health_dekho_app.recommendation.DTO.RecommendedResponse;
import com.demo.health_dekho_app.recommendation.entity.AIRecommendationItemEntity;
import com.demo.health_dekho_app.recommendation.mapper.AIRecommendationMapper;
import com.demo.health_dekho_app.recommendation.prompt.RecommendationPrompt;
import com.demo.health_dekho_app.recommendation.repository.AIRecommendationItemRepository;
import com.demo.health_dekho_app.recommendation.tools.AvailableProductsTool;
import com.demo.health_dekho_app.repository.CustomerRepository;
import com.demo.health_dekho_app.repository.InsuranceProductRepository;

@Service
public class RecommendationService {

    private final ChatClient chatClient;
    private final AvailableProductsTool availableProductsTool;
    private final RecommendationPrompt recommendationPrompt;
    private final CurrentUserService currentUserService;
    private final CustomerRepository customerRepository;
    private final InsuranceProductRepository insuranceProductRepository;
    private final AIRecommendationItemRepository aiRecommendationItemRepository;
    private final AIRecommendationMapper aiRecommendationMapper;

    @Value("${app.ai.model}")
    private String aiModel;

    public RecommendationService(
            ChatClient chatClient,
            AvailableProductsTool availableProductsTool,
            RecommendationPrompt recommendationPrompt,
            CurrentUserService currentUserService,
            CustomerRepository customerRepository,
            InsuranceProductRepository insuranceProductRepository,
            AIRecommendationItemRepository aiRecommendationItemRepository,
            AIRecommendationMapper aiRecommendationMapper) {

        this.chatClient = chatClient;
        this.availableProductsTool = availableProductsTool;
        this.recommendationPrompt = recommendationPrompt;
        this.currentUserService = currentUserService;
        this.customerRepository = customerRepository;
        this.insuranceProductRepository = insuranceProductRepository;
        this.aiRecommendationItemRepository = aiRecommendationItemRepository;
        this.aiRecommendationMapper = aiRecommendationMapper;
    }

    @Transactional
    public RecommendedProducts getRecommendations(
            RecommendationRequest request) {

        // 1. Get authenticated customer
        CustomerEntity customer = customerRepository
                .findById(currentUserService.getCurrentCustomerId())
                .orElseThrow(() ->
                        new CustomerNotFoundException("Customer not found"));

        // 2. Calculate age using customer's database DOB
        LocalDate dob = customer.getDateOfBirth();

        if (dob == null || dob.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Invalid customer date of birth");
        }

        Integer age = Period.between(dob, LocalDate.now()).getYears();

        // 3. AI finds and recommends suitable products
        AIRecommendedProductsResponse aiResponse = chatClient.prompt()
                .system(recommendationPrompt.getSystemPrompt())
                .user(recommendationPrompt.getUserPrompt(request, age))
                .tools(availableProductsTool)
                .call()
                .entity(AIRecommendedProductsResponse.class);

        if (aiResponse == null || aiResponse.recommendations() == null) {
            throw new IllegalStateException("Invalid AI response");
        }

        // 4. Validate recommendations
        Set<Long> processedIds = new HashSet<>();
        Set<Integer> processedRanks = new HashSet<>();

        List<AIRecommendationItemEntity> recommendations =
                new ArrayList<>();

        for (AIRecommedProducts aiItem : aiResponse.recommendations()) {

            if (aiItem.productId() == null
                    || aiItem.rankOrder() == null
                    || aiItem.rankOrder() < 1
                    || aiItem.RecommendationReason() == null
                    || aiItem.suitability() == null
                    || !processedIds.add(aiItem.productId())
                    || !processedRanks.add(aiItem.rankOrder())) {
                continue;
            }

            // 5. Verify product exists and is eligible
            InsuranceProductEntity product = insuranceProductRepository
                    .findById(aiItem.productId())
                    .orElse(null);

            if (product == null
                    || !Boolean.TRUE.equals(product.getActive())
                    || age < product.getMinEntryAge()
                    || age > product.getMaxEntryAge()) {
                continue;
            }

            // 6. Create recommendation entity
            AIRecommendationItemEntity item =
                    new AIRecommendationItemEntity();

            item.setCustomer(customer);
            item.setProduct(product);
            item.setCustomerGoal(request.goalsAndPreferences());
            item.setCustomerAge(age);
            item.setAiModel(aiModel);
            item.setRecommendationReason(
                    aiItem.RecommendationReason());
            item.setSuitability(aiItem.suitability());

            recommendations.add(item);
        }

        // 7. Save recommendation records
        List<AIRecommendationItemEntity> savedItems =
                aiRecommendationItemRepository.saveAll(recommendations);

        // 8. Map saved entities by product ID
        Map<Long, AIRecommendationItemEntity> savedMap =
                savedItems.stream()
                        .collect(Collectors.toMap(
                                item -> item.getProduct().getProductId(),
                                Function.identity()
                        ));

        // 9. Sort using AI ranking and create response
        List<RecommendedResponse> responses =
                aiResponse.recommendations().stream()
                        .filter(aiItem ->
                                savedMap.containsKey(aiItem.productId()))
                        .sorted(Comparator.comparing(
                                AIRecommedProducts::rankOrder))
                        .map(aiItem -> aiRecommendationMapper.toResponse(
                                savedMap.get(aiItem.productId()),
                                aiItem.rankOrder()))
                        .toList();

        return new RecommendedProducts(responses);
    }
}
