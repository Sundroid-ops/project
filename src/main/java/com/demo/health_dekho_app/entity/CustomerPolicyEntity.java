package com.demo.health_dekho_app.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customer_policy")
public class CustomerPolicyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "policy_id")
    private Long policyId;

    @Column(name = "policy_number", nullable = false, unique = true)
    private String policyNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private InsuranceProductEntity product;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "maturity_date", nullable = false)
    private LocalDate maturityDate;

    @Column(name = "premium_frequency", nullable = false)
    private String premiumFrequency;

    @Column(name = "premium_amount")
    private BigDecimal premiumAmount;

    @Column(name = "sum_insured")
    private BigDecimal sumInsured;

    @Column(name = "total_premium_payable")
    private BigDecimal totalPremiumPayable;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(
        mappedBy = "policy",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    private List<PremiumInstallmentEntity> installments = new ArrayList<>();

    public void addInstallment(PremiumInstallmentEntity installment) {
        installments.add(installment);
        installment.setPolicy(this);
    }


    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getPolicyId() {
        return policyId;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public CustomerEntity getCustomer() {
        return customer;
    }

    public InsuranceProductEntity getProduct() {
        return product;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public String getPremiumFrequency() {
        return premiumFrequency;
    }

    public BigDecimal getPremiumAmount() {
        return premiumAmount;
    }

    public BigDecimal getSumInsured() {
        return sumInsured;
    }

    public String getStatus() {
        return status;
    }


    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }


    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }


    public void setCustomer(CustomerEntity customer) {
        this.customer = customer;
    }


    public void setProduct(InsuranceProductEntity product) {
        this.product = product;
    }


    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }


    public void setMaturityDate(LocalDate maturityDate) {
        this.maturityDate = maturityDate;
    }


    public void setPremiumFrequency(String premiumFrequency) {
        this.premiumFrequency = premiumFrequency;
    }


    public void setPremiumAmount(BigDecimal premiumAmount) {
        this.premiumAmount = premiumAmount;
    }


    public void setSumInsured(BigDecimal sumInsured) {
        this.sumInsured = sumInsured;
    }


    public void setTotalPremiumPayable(BigDecimal totalPremiumPayable) {
        this.totalPremiumPayable = totalPremiumPayable;
    }


    public void setStatus(String status) {
        this.status = status;
    }


    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }


    public void setInstallments(List<PremiumInstallmentEntity> installments) {
        this.installments = installments;
    }

    
}