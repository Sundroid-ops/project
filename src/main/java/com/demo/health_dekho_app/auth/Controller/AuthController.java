package com.demo.health_dekho_app.auth.Controller;

import jakarta.validation.Valid;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.demo.health_dekho_app.auth.DTO.LoginRequest;
import com.demo.health_dekho_app.auth.DTO.LoginResponse;
import com.demo.health_dekho_app.auth.DTO.SignupRequest;
import com.demo.health_dekho_app.auth.DTO.SignupResponse;
import com.demo.health_dekho_app.auth.Service.AuthService;
import com.demo.health_dekho_app.auth.Service.CurrentUserService;
import com.demo.health_dekho_app.auth.Service.CustomerService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CustomerService customerService;
    private final CurrentUserService currentUserService;

    public AuthController(AuthService authService, CustomerService customerService,
            CurrentUserService currentUserService) {
        this.authService = authService;
        this.customerService = customerService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/signup")
    public ResponseEntity<SignupResponse> signup(
        @Valid @RequestBody SignupRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(customerService.registerCustomer(request));
    }
    
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser() {

        Long customerId = currentUserService.getCurrentCustomerId();
        String email = currentUserService.getCurrentCustomerEmail();

        return Map.of(
                "customerId", customerId,
                "email", email
        );
    }
}