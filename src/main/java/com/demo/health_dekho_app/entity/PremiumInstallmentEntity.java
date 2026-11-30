package com.demo.health_dekho_app.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.demo.health_dekho_app.entity.enums.InstallmentStatus;

import jakarta.persistence.*;

@Entity
@Table(name = "premium_installments")
public class PremiumInstallmentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "installment_id")
    private Long installmentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private CustomerPolicyEntity policy;

    @Column(name = "installment_number", nullable = false)
    private Integer installmentNumber;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "grace_period_end_date", nullable = false)
    private LocalDate gracePeriodEndDate;

    @Column(name = "premium_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal premiumAmount;

    @Column(name = "penalty_amount", precision = 15, scale = 2, nullable = false)
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    @Column(name = "amount_paid", nullable = false, precision = 15, scale = 2)
    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", length = 20, nullable = false)
    private InstallmentStatus paymentStatus = InstallmentStatus.PENDING;

    @OneToMany(
        mappedBy = "installment",
        cascade = CascadeType.ALL
    )
    private List<PremiumPaymentEntity> payments = new ArrayList<>();

    public void addPayment(PremiumPaymentEntity payment) {
        payments.add(payment);
        payment.setInstallment(this);
    }

    public Long getInstallmentId() {
        return installmentId;
    }

    public void setInstallmentId(Long installmentId) {
        this.installmentId = installmentId;
    }

    public CustomerPolicyEntity getPolicy() {
        return policy;
    }

    public void setPolicy(CustomerPolicyEntity policy) {
        this.policy = policy;
    }

    public Integer getInstallmentNumber() {
        return installmentNumber;
    }

    public void setInstallmentNumber(Integer installmentNumber) {
        this.installmentNumber = installmentNumber;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDate getGracePeriodEndDate() {
        return gracePeriodEndDate;
    }

    public void setGracePeriodEndDate(LocalDate gracePeriodEndDate) {
        this.gracePeriodEndDate = gracePeriodEndDate;
    }

    public BigDecimal getPremiumAmount() {
        return premiumAmount;
    }

    public void setPremiumAmount(BigDecimal premiumAmount) {
        this.premiumAmount = premiumAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public InstallmentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(InstallmentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public List<PremiumPaymentEntity> getPayments() {
        return payments;
    }

    public void setPayments(List<PremiumPaymentEntity> payments) {
        this.payments = payments;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    public void setPenaltyAmount(BigDecimal penaltyAmount) {
        this.penaltyAmount = penaltyAmount;
    }

    
}