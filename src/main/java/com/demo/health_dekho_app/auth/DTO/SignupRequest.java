package com.demo.health_dekho_app.auth.DTO;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record SignupRequest(

        @NotBlank(message = "Customer name is required")
        @Size(max = 100)
        String customerName,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        @Size(max = 150)
        String email,

        @Size(max = 250)
        String address,

        @NotBlank(message = "Phone number is required")
        @Size(max = 15)
        String phoneNumber

) {}