package com.demo.health_dekho_app.DTO;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CustomerPolicyResponse(
    String policyNumber,
    String policyName,
    String policyType,
    Integer policyTermYears,
    LocalDate policyStartDate,
    LocalDate policyMaturityDate,
    String premiumFrequency,
    BigDecimal premiumAmount,
    BigDecimal sumInsured,
    String policyStatus

) {}