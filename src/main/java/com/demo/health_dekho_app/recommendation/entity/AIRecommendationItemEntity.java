package com.demo.health_dekho_app.recommendation.entity;

import java.time.OffsetDateTime;

import com.demo.health_dekho_app.entity.CustomerEntity;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "policy_recommendations")
public class AIRecommendationItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "recommendation_id")
    private Long recommendationItemId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private InsuranceProductEntity product;

    @Column(name = "customer_goal", length = 500, nullable = false)
    private String customerGoal;

    @Column(name = "customer_age", nullable = false)
    private Integer customerAge;

    @Column(name = "ai_model", length = 100, nullable = false)
    private String aiModel;

    @Column(name = "recommendation_reason", nullable = false)
    private String recommendationReason;

    @Column(name = "suitability_description", nullable = false)
    private String suitability;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = OffsetDateTime.now();
    }

    public Long getRecommendationItemId() {
        return recommendationItemId;
    }

    public void setRecommendationItemId(Long recommendationItemId) {
        this.recommendationItemId = recommendationItemId;
    }

    public CustomerEntity getCustomer() {
        return customer;
    }

    public void setCustomer(CustomerEntity customer) {
        this.customer = customer;
    }

    public InsuranceProductEntity getProduct() {
        return product;
    }

    public void setProduct(InsuranceProductEntity product) {
        this.product = product;
    }

    public String getCustomerGoal() {
        return customerGoal;
    }

    public void setCustomerGoal(String customerGoal) {
        this.customerGoal = customerGoal;
    }

    public Integer getCustomerAge() {
        return customerAge;
    }

    public void setCustomerAge(Integer customerAge) {
        this.customerAge = customerAge;
    }

    public String getAiModel() {
        return aiModel;
    }

    public void setAiModel(String aiModel) {
        this.aiModel = aiModel;
    }

    public String getRecommendationReason() {
        return recommendationReason;
    }

    public void setRecommendationReason(String recommendationReason) {
        this.recommendationReason = recommendationReason;
    }

    public String getSuitability() {
        return suitability;
    }

    public void setSuitability(String suitability) {
        this.suitability = suitability;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    
}