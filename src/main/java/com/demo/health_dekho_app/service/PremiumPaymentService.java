package com.demo.health_dekho_app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.demo.health_dekho_app.DTO.PremiumPaymentResponse;
import com.demo.health_dekho_app.auth.Service.CurrentUserService;
import com.demo.health_dekho_app.entity.CustomerPolicyEntity;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;
import com.demo.health_dekho_app.entity.PremiumInstallmentEntity;
import com.demo.health_dekho_app.entity.PremiumPaymentEntity;
import com.demo.health_dekho_app.repository.PremiumPaymentRepository;

@Service 
public class PremiumPaymentService {

    private final PremiumPaymentRepository premiumPaymentRepository;
    //private final PremiumPaymentMapper premiumPaymentMapper;
    private final CurrentUserService currentUserService;
    

    public PremiumPaymentService(PremiumPaymentRepository premiumPaymentRepository,
            CurrentUserService currentUserService) {
        this.premiumPaymentRepository = premiumPaymentRepository;
        this.currentUserService = currentUserService;
    }

    public List<PremiumPaymentResponse> getPremiumPaidDetails() {

        Long customerId = currentUserService.getCurrentCustomerId();

        List<PremiumPaymentEntity> payments =
                premiumPaymentRepository.findPaymentsByCustomerId(customerId);

        return payments.stream()
            .map(payment -> {

                PremiumInstallmentEntity installment = payment.getInstallment();
                CustomerPolicyEntity policy = installment.getPolicy();
                InsuranceProductEntity product = policy.getProduct();

                return new PremiumPaymentResponse(
                        payment.getPaymentId(),
                        payment.getReceiptNumber(),
                        payment.getTransactionReference(),
                        payment.getPaymentDate(),
                        payment.getPremiumPaid(),
                        payment.getPenaltyPaid(),
                        payment.getPaymentMethod(),
                        payment.getCreatedAt(),

                        installment.getInstallmentNumber(),
                        installment.getPremiumAmount(),
                        installment.getPaymentStatus().name(),

                        policy.getPolicyId(),
                        policy.getPolicyNumber(),
                        product.getPolicyName(),
                        product.getPolicyType()
                );
            })
            .toList();
    }
}
