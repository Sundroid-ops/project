package com.demo.health_dekho_app.DTO;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PolicyRegistrationRequest(

        @NotNull 
        Long productId,

        @NotNull
        @Min (1)
        Integer customerAge,

        @NotBlank 
        String phone,

        @NotNull
        @DecimalMin ("0.01")
        BigDecimal paymentAmount,

        @NotBlank
        String paymentMethod

) {}