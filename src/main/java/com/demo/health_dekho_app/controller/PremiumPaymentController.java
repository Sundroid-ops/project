package com.demo.health_dekho_app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.health_dekho_app.DTO.PremiumPaymentResponse;
import com.demo.health_dekho_app.service.PremiumPaymentService;

@RestController 
@RequestMapping ("/api/payments")
public class PremiumPaymentController {

    private final PremiumPaymentService premiumPaymentService;

    public PremiumPaymentController(PremiumPaymentService premiumPaymentService) {
        this.premiumPaymentService = premiumPaymentService;
    }

    @GetMapping ("/premium-paid")
    public ResponseEntity<List<PremiumPaymentResponse>> getPremiumPaidDetails() {

        return ResponseEntity.ok(
                premiumPaymentService.getPremiumPaidDetails()
        );
    }
}
