package com.demo.health_dekho_app.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.demo.health_dekho_app.entity.enums.InstallmentStatus;

@Entity
@Table(name = "premium_installment")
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

    @Column(name = "scheduled_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal scheduledAmount;

    @Column(name = "paid_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private InstallmentStatus paymentStatus;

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

    public BigDecimal getScheduledAmount() {
        return scheduledAmount;
    }

    public void setScheduledAmount(BigDecimal scheduledAmount) {
        this.scheduledAmount = scheduledAmount;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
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

    
}