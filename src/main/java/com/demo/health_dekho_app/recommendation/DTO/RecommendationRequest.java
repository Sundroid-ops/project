package com.demo.health_dekho_app.recommendation.DTO;

import java.time.LocalDate;

public record RecommendationRequest(
    LocalDate date_of_birth,
    String goalsAndPreferences,
    String preferredTerm,
    String insuranceType
){}
