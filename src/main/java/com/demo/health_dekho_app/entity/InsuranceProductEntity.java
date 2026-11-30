package com.demo.health_dekho_app.entity;

import java.math.BigDecimal;

import com.demo.health_dekho_app.entity.enums.PremiumFrequency;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;

@Entity
@Table(name = "insurance_products")
public class InsuranceProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_code", length = 30, nullable = false, unique = true)
    private String productCode;

    @Column(name = "policy_name", length = 150, nullable = false)
    private String policyName;

    @Column(name = "policy_type", length = 50, nullable = false)
    private String policyType;

    @Column(name = "policy_term_years", nullable = false)
    private Integer policyTermYears;

    @Enumerated(EnumType.STRING)
    @Column(name = "premium_frequency", length = 20, nullable = false)
    private PremiumFrequency premiumFrequency;

    @Column(name = "premium_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal premiumAmount;

    @Column(name = "sum_insured", precision = 15, scale = 2, nullable = false)
    private BigDecimal sumInsured;

    @Min(18)
    @Column(name = "min_entry_age", nullable = false)
    private Integer minEntryAge = 18;

    @Max(65)
    @Column(name = "max_entry_age", nullable = false)
    private Integer maxEntryAge = 65;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getPolicyName() {
        return policyName;
    }

    public void setPolicyName(String policyName) {
        this.policyName = policyName;
    }

    public String getPolicyType() {
        return policyType;
    }

    public void setPolicyType(String policyType) {
        this.policyType = policyType;
    }

    public Integer getPolicyTermYears() {
        return policyTermYears;
    }

    public void setPolicyTermYears(Integer policyTermYears) {
        this.policyTermYears = policyTermYears;
    }

    public BigDecimal getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(BigDecimal premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public BigDecimal getSumInsured() {
        return sumInsured;
    }

    public void setSumInsured(BigDecimal sumInsured) {
        this.sumInsured = sumInsured;
    }

    public Integer getMinEntryAge() {
        return minEntryAge;
    }

    public void setMinEntryAge(Integer minEntryAge) {
        this.minEntryAge = minEntryAge;
    }

    public Integer getMaxEntryAge() {
        return maxEntryAge;
    }

    public void setMaxEntryAge(Integer maxEntryAge) {
        this.maxEntryAge = maxEntryAge;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public PremiumFrequency getPremiumFrequency() {
        return premiumFrequency;
    }

    public void setPremiumFrequency(PremiumFrequency premiumFrequency) {
        this.premiumFrequency = premiumFrequency;
    }
}