package com.demo.health_dekho_app.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.demo.health_dekho_app.DTO.PremiumPaymentResponse;
import com.demo.health_dekho_app.auth.Service.CurrentUserService;
import com.demo.health_dekho_app.entity.PremiumPaymentEntity;
import com.demo.health_dekho_app.mapper.PremiumPaymentMapper;
import com.demo.health_dekho_app.repository.PremiumPaymentRepository;

@Service 
public class PremiumPaymentService {

    private final PremiumPaymentRepository premiumPaymentRepository;
    private final PremiumPaymentMapper premiumPaymentMapper;
    private final CurrentUserService currentUserService;
    

    public PremiumPaymentService(PremiumPaymentRepository premiumPaymentRepository,
            PremiumPaymentMapper premiumPaymentMapper, CurrentUserService currentUserService) {
        this.premiumPaymentRepository = premiumPaymentRepository;
        this.premiumPaymentMapper = premiumPaymentMapper;
        this.currentUserService = currentUserService;
    }

    public List<PremiumPaymentResponse> getPremiumPaidDetails() {

        Long customerId = currentUserService.getCurrentUserId();

        List<PremiumPaymentEntity> payments =
                premiumPaymentRepository.findPaymentsByCustomerId(customerId);

        return premiumPaymentMapper.toResponseList(payments);
    }
}
