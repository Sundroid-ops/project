package com.demo.health_dekho_app.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;
import java.util.Locale;
import java.util.UUID;

import org.apache.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
import com.demo.health_dekho_app.entity.enums.PaymentMethod;
import com.demo.health_dekho_app.exception.CustomerNotFoundException;
import com.demo.health_dekho_app.exception.ProductAlreadyRegisteredException;
import com.demo.health_dekho_app.exception.ProudctNotFoundOrNotActiveException;
import com.demo.health_dekho_app.mapper.CustomerPolicyMapper;
import com.demo.health_dekho_app.mapper.PremiumPaymentMapper;
import com.demo.health_dekho_app.mapper.RegistrationDetailsMapper;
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
        private final RegistrationDetailsMapper registrationDetailsMapper;
        private final PremiumPaymentRepository premiumPaymentRepository;
        private final CustomerPolicyMapper customerPolicyMapper;
        private final PremiumPaymentMapper premiumPaymentMapper;

        
        
    public PolicyRegistrationService(CustomerRepository customerRepository,
                        InsuranceProductRepository insuranceProductRepository,
                        CustomerPolicyRepository customerPolicyRepository, CurrentUserService currentUserService,
                        RegistrationDetailsMapper registrationDetailsMapper,
                        PremiumPaymentRepository premiumPaymentRepository, CustomerPolicyMapper customerPolicyMapper,
                        PremiumPaymentMapper premiumPaymentMapper) {
                this.customerRepository = customerRepository;
                this.insuranceProductRepository = insuranceProductRepository;
                this.customerPolicyRepository = customerPolicyRepository;
                this.currentUserService = currentUserService;
                this.registrationDetailsMapper = registrationDetailsMapper;
                this.premiumPaymentRepository = premiumPaymentRepository;
                this.customerPolicyMapper = customerPolicyMapper;
                this.premiumPaymentMapper = premiumPaymentMapper;
        }

    private int getFrequencyMonths(String frequency) {

        return switch (frequency.toUpperCase()) {
            case "MONTHLY" -> 1;
            case "QUARTERLY" -> 3;
            case "HALF_YEARLY" -> 6;
            case "YEARLY" -> 12;
            default -> throw new RuntimeException(
                    "Unsupported premium frequency: " + frequency
            );
        };
    }

    private String generatePolicyNumber(String policyType) {
       String prefix = switch (policyType.toUpperCase()) {
         case "HEALTH" -> "HLT";
         case "LIFE" -> "LIF";
         case "MOTOR" -> "MTR";
         case "TRAVEL" -> "TRV";
         case "ACCIDENT" -> "ACC";
         case "CRITICAL_ILLNESS" -> "CRI";

        default -> "POL";
    };

    return prefix + "-" + LocalDate.now().getYear() + "-" + UUID.randomUUID();
}

    public String transactionReference() {
        return "TXN-" + UUID.randomUUID();
    }


        @Transactional
        public PolicyRegistrationResponse registerPolicy(
                PolicyRegistrationRequest request) {

                // 1. Get authenticated customer
                Long customerId = currentUserService.getCurrentUserId();

                CustomerEntity customer = customerRepository.findById(customerId)
                        .orElseThrow(() -> new CustomerNotFoundException(
                                "Customer not found"
                        ));

                // 2. Fetch active insurance product
                InsuranceProductEntity product =
                        insuranceProductRepository.findByProductIdAndActiveTrue(
                                request.productId()
                        ).orElseThrow(() -> new RuntimeException(
                                "Insurance product not found"
                        ));

                // 3. Prevent duplicate registration
                boolean alreadyRegistered =
                        customerPolicyRepository
                                .existsByCustomer_CustomerIdAndProduct_ProductId(
                                        customerId,
                                        product.getProductId()
                                );

                if (alreadyRegistered) {
                        throw new RuntimeException(
                                "You have already registered for this product"
                        );
                }

                // 4. Validate actual customer age
                int actualAge = request.customerAge();

                if (actualAge < product.getMinEntryAge()
                        || actualAge > product.getMaxEntryAge()) {

                        throw new RuntimeException(
                                "Customer age is outside the eligible age range"
                        );
                }

                // 5. Get product details from database
                int termMonths = product.getTermMonths();

                BigDecimal premiumAmount = product.getPremiumAmount();
                BigDecimal sumInsured = product.getSumInsured();

                String premiumFrequency =
                        String.valueOf(product.getPremiumFrequency());

                int frequencyMonths = getFrequencyMonths(premiumFrequency);

                if (termMonths <= 0 || termMonths % frequencyMonths != 0) {
                        throw new RuntimeException(
                                "Invalid policy term or premium frequency"
                        );
                }

                int installmentCount = termMonths / frequencyMonths;

                // 6. Validate initial payment
                BigDecimal paymentAmount = request.paymentAmount();

                if (paymentAmount == null ||
                        paymentAmount.compareTo(BigDecimal.ZERO) <= 0) {

                        throw new IllegalArgumentException(
                                "Payment amount must be greater than zero"
                        );
                }

                if (paymentAmount.compareTo(premiumAmount) > 0) {
                        throw new IllegalArgumentException(
                                "Payment amount cannot exceed the first installment premium"
                        );
                }

                PaymentMethod paymentMethod = request.paymentMethod();

                if (paymentMethod == null) {
                        throw new IllegalArgumentException(
                                "Payment method is required"
                        );
                }

                // 7. Calculate policy dates and total premium
                LocalDate startDate = LocalDate.now();

                LocalDate maturityDate =
                        startDate.plusMonths(termMonths);

                BigDecimal totalPremiumPayable =
                        premiumAmount.multiply(
                                BigDecimal.valueOf(installmentCount)
                        );

                // 8. Generate policy number
                String policyNumber =
                        generatePolicyNumber(product.getPolicyType());

                // 9. Create policy
                CustomerPolicyEntity policy = customerPolicyMapper.toEntity(
                        policyNumber,
                        customer,
                        product,
                        startDate,
                        maturityDate,
                        premiumFrequency,
                        premiumAmount,
                        sumInsured,
                        totalPremiumPayable
                );

                // 10. Create only the first installment

                PremiumInstallmentEntity firstInstallment =
                        new PremiumInstallmentEntity();

                firstInstallment.setInstallmentNumber(1);
                firstInstallment.setDueDate(startDate);

                firstInstallment.setGracePeriodEndDate(
                        startDate.plusMonths(1)
                );

                firstInstallment.setScheduledAmount(premiumAmount);
                firstInstallment.setPaidAmount(paymentAmount);

                if (paymentAmount.compareTo(premiumAmount) == 0) {
                        firstInstallment.setPaymentStatus(InstallmentStatus.PAID);
                } else {
                        firstInstallment.setPaymentStatus(InstallmentStatus.PARTIALLY_PAID);
                }

                policy.addInstallment(firstInstallment);

                // 11. Save policy with customer
                CustomerPolicyEntity savedPolicy =
                        customerPolicyRepository.save(policy);

                // 12. Save initial payment history
                PremiumPaymentEntity payment =
                        premiumPaymentMapper.toEntity(
                                firstInstallment,
                                transactionReference(),
                                OffsetDateTime.now(),
                                paymentAmount,
                                paymentMethod
                        );

                premiumPaymentRepository.save(payment);

                System.out.println("\ncompleted : " + true + "\n");

                // 13. Return registration response
                return new PolicyRegistrationResponse(
                        savedPolicy.getPolicyId(),
                        savedPolicy.getPolicyNumber(),
                        product.getPolicyName(),
                        product.getPolicyType(),
                        startDate,
                        maturityDate,
                        termMonths,
                        premiumFrequency,
                        premiumAmount,
                        totalPremiumPayable,
                        sumInsured,
                        paymentAmount,
                        paymentMethod.name(),
                        "SUCCESS",
                        savedPolicy.getStatus()
                );
        }


    @Transactional
    public RegistrationDetailsResponse getRegistrationDetails(Long productId) {

        Long customerId = currentUserService.getCurrentUserId();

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

        return registrationDetailsMapper.toResponse(customer, product);
    }
}
