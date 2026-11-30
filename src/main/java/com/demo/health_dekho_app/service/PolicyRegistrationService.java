package com.demo.health_dekho_app.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.health_dekho_app.DTO.PolicyRegistrationRequest;
import com.demo.health_dekho_app.DTO.PolicyRegistrationResponse;
import com.demo.health_dekho_app.DTO.RegistrationDetailsResponse;
import com.demo.health_dekho_app.auth.Service.CurrentUserService;
import com.demo.health_dekho_app.entity.CustomerEntity;
import com.demo.health_dekho_app.entity.CustomerPolicyEntity;
import com.demo.health_dekho_app.entity.InsuranceProductEntity;
import com.demo.health_dekho_app.entity.PremiumInstallmentEntity;
import com.demo.health_dekho_app.entity.PremiumPaymentEntity;
import com.demo.health_dekho_app.entity.enums.InstallmentStatus;
import com.demo.health_dekho_app.entity.enums.PremiumFrequency;
import com.demo.health_dekho_app.exception.CustomerNotFoundException;
import com.demo.health_dekho_app.exception.ProductAlreadyRegisteredException;
import com.demo.health_dekho_app.exception.ProudctNotFoundOrNotActiveException;
import com.demo.health_dekho_app.mapper.CustomerPolicyMapper;
import com.demo.health_dekho_app.repository.CustomerPolicyRepository;
import com.demo.health_dekho_app.repository.CustomerRepository;
import com.demo.health_dekho_app.repository.InsuranceProductRepository;
import com.demo.health_dekho_app.repository.PremiumPaymentRepository;


@Service 
public class PolicyRegistrationService {

        private final CustomerRepository customerRepository;
        private final InsuranceProductRepository insuranceProductRepository;
        private final CustomerPolicyRepository customerPolicyRepository;
        private final CurrentUserService currentUserService;
        //private final RegistrationDetailsMapper registrationDetailsMapper;
        private final PremiumPaymentRepository premiumPaymentRepository;
        private final CustomerPolicyMapper customerPolicyMapper;
        //private final PremiumPaymentMapper premiumPaymentMapper;

    public PolicyRegistrationService(CustomerRepository customerRepository,
                        InsuranceProductRepository insuranceProductRepository,
                        CustomerPolicyRepository customerPolicyRepository, CurrentUserService currentUserService,
                        PremiumPaymentRepository premiumPaymentRepository, CustomerPolicyMapper customerPolicyMapper
            ) {
                this.customerRepository = customerRepository;
                this.insuranceProductRepository = insuranceProductRepository;
                this.customerPolicyRepository = customerPolicyRepository;
                this.currentUserService = currentUserService;
                this.premiumPaymentRepository = premiumPaymentRepository;
                this.customerPolicyMapper = customerPolicyMapper;
        }

        private int getFrequencyMonths(PremiumFrequency frequency) {

            return switch (frequency) {
                case MONTHLY -> 1;
                case QUATERLY -> 3;
                case HALF_YEARLY -> 6;
                case YEARLY -> 12;
                default -> throw new RuntimeException(
                    "No Value found for frequency"
                );
            };
        }

        private String generatePolicyNumber(String policyType) {
                return UUID.randomUUID()
                            .toString().substring(0, 12).toUpperCase();
        }

        private String transactionReference() {
                return "TXN-" + UUID.randomUUID()
                    .toString().substring(0, 12).toUpperCase();
        }

        private String generateReceiptNumber() {
                return "RCP-" + UUID.randomUUID()
                                .toString().substring(0, 12).toUpperCase();
        }

    
    @Transactional
    public PolicyRegistrationResponse registerPolicy(
            PolicyRegistrationRequest request) {

        // 1. Get authenticated customer
        Long customerId = currentUserService.getCurrentCustomerId();

        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException("Customer not found"));

        // 2. Fetch active insurance product
        InsuranceProductEntity product =
                insuranceProductRepository.findByProductIdAndActiveTrue(
                        request.productId()
                ).orElseThrow(() ->
                        new ProudctNotFoundOrNotActiveException(
                                "Active product not found"));

        // 3. Prevent duplicate registration
        boolean alreadyRegistered =
                customerPolicyRepository
                        .existsByCustomer_CustomerIdAndProduct_ProductId(
                                customerId,
                                product.getProductId()
                        );

        if (alreadyRegistered) {
            throw new ProductAlreadyRegisteredException(
                    "You have already registered for this product");
        }

        // 4. Validate actual customer age using database DOB
        int actualAge = request.customerAge();

        if (actualAge < product.getMinEntryAge()
                || actualAge > product.getMaxEntryAge()) {

            throw new IllegalArgumentException(
                    "Customer age is outside the eligible age range");
        }

        // 5. Get product details
        int policyTermYears = product.getPolicyTermYears();
        int termMonths = policyTermYears * 12;

        BigDecimal premiumAmount = product.getPremiumAmount();
        BigDecimal sumInsured = product.getSumInsured();

        PremiumFrequency premiumFrequency = product.getPremiumFrequency();

        int frequencyMonths = getFrequencyMonths(premiumFrequency);

        if (policyTermYears <= 0 || termMonths % frequencyMonths != 0) {
            throw new IllegalArgumentException(
                    "Invalid policy term or premium frequency");
        }

        int installmentCount = termMonths / frequencyMonths;

        // 6. Validate initial payment
        BigDecimal paymentAmount = request.paymentAmount();

        if (paymentAmount == null ||
                paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero");
        }

        if (paymentAmount.compareTo(premiumAmount) > 0) {
            throw new IllegalArgumentException(
                    "Payment amount cannot exceed the first installment premium");
        }

        String paymentMethod = request.paymentMethod();

        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Payment method is required");
        }

        // 7. Calculate policy dates and total premium
        LocalDate startDate = LocalDate.now();
        LocalDate maturityDate = startDate.plusYears(policyTermYears);

        BigDecimal totalPremiumPayable = premiumAmount.multiply(
                BigDecimal.valueOf(installmentCount)
        );

        // 8. Generate policy number
        String policyNumber = generatePolicyNumber(product.getPolicyType());

        // 9. Create policy
        CustomerPolicyEntity policy = customerPolicyMapper.toEntity(
                policyNumber,
                customer,
                product,
                startDate,
                maturityDate,
                policyTermYears,
                premiumFrequency,
                premiumAmount,
                sumInsured,
                totalPremiumPayable
        );

        // 10. Create first installment
        PremiumInstallmentEntity firstInstallment =
                new PremiumInstallmentEntity();

        firstInstallment.setInstallmentNumber(1);
        firstInstallment.setDueDate(startDate);

        firstInstallment.setGracePeriodEndDate(
                startDate.plusMonths(1)
        );

        firstInstallment.setPremiumAmount(premiumAmount);
        firstInstallment.setAmountPaid(paymentAmount);
        firstInstallment.setPenaltyAmount(BigDecimal.ZERO);

        if (paymentAmount.compareTo(premiumAmount) == 0) {
            firstInstallment.setPaymentStatus(InstallmentStatus.PAID);
        } else {
            firstInstallment.setPaymentStatus(
                    InstallmentStatus.PARTIALLY_PAID
            );
        }

        // 11. Attach installment to policy
        policy.addInstallment(firstInstallment);

        // 12. Save policy and installment
        CustomerPolicyEntity savedPolicy =
                customerPolicyRepository.save(policy);

        // 13. Create initial payment history
        PremiumPaymentEntity payment = new PremiumPaymentEntity();

        payment.setInstallment(firstInstallment);
        payment.setReceiptNumber(generateReceiptNumber());
        payment.setTransactionReference(transactionReference());
        payment.setPremiumPaid(paymentAmount);
        payment.setPenaltyPaid(BigDecimal.ZERO);
        payment.setPaymentMethod(paymentMethod);

        premiumPaymentRepository.save(payment);

        // 14. Return registration response
        return new PolicyRegistrationResponse(
            savedPolicy.getPolicyId(),
            savedPolicy.getPolicyNumber(),
            product.getPolicyName(),
            product.getPolicyType(),

            savedPolicy.getPolicyStartDate(),
            savedPolicy.getPolicyMaturityDate(),

            savedPolicy.getPolicyTermYears(),
            savedPolicy.getPremiumFrequency(),

            savedPolicy.getPremiumAmount(),
            savedPolicy.getTotalPremiumPayable(),
            savedPolicy.getSumInsured(),

            firstInstallment.getAmountPaid(),
            firstInstallment.getPenaltyAmount(),
            firstInstallment.getPaymentStatus().name(),

            savedPolicy.getPolicyStatus(),
            request.paymentMethod()
        );
}



    @Transactional
    public RegistrationDetailsResponse getRegistrationDetails(Long productId) {

        Long customerId = currentUserService.getCurrentCustomerId();

        CustomerEntity customer = customerRepository.findById(customerId)
            .orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

        InsuranceProductEntity product =
            insuranceProductRepository.findById(productId)
                .orElseThrow(() -> new ProudctNotFoundOrNotActiveException("Active product not found"));

        boolean alreadyRegistered = 
            customerPolicyRepository.
                existsByCustomer_CustomerIdAndProduct_ProductId(customerId, productId);

        if (alreadyRegistered) {
            throw new ProductAlreadyRegisteredException(
                "You have already registered for this product"
            );
        }

        return new RegistrationDetailsResponse(
            product.getProductId(),
            product.getProductCode(),
            product.getPolicyName(),
            product.getPolicyType(),
            product.getPolicyTermYears(),
            product.getPremiumFrequency(),
            product.getPremiumAmount(),
            product.getSumInsured(),
            product.getMinEntryAge(),
            product.getMaxEntryAge(),
            customer.getCustomerName(),
            customer.getDateOfBirth(),
            customer.getPhoneNumber()
    );
    }
}
