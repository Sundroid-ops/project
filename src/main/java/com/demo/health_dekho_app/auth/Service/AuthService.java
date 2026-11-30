package com.demo.health_dekho_app.auth.Service;

import com.demo.health_dekho_app.auth.DTO.LoginRequest;
import com.demo.health_dekho_app.auth.DTO.LoginResponse;
import com.demo.health_dekho_app.auth.Security.JwtService;
import com.demo.health_dekho_app.entity.CustomerEntity;
import com.demo.health_dekho_app.repository.CustomerRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String configuredPasswordHash;
    private final long expiration;

    public AuthService(
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            @Value("${security.jwt.expiration-ms}") long expiration,
            @Value("${app.insurance.admin.password}") String configuredPassword) {

        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.configuredPasswordHash = passwordEncoder.encode(configuredPassword);
        this.expiration = expiration;
    }

    public LoginResponse login(LoginRequest request) {

        CustomerEntity customer = customerRepository
                .findByEmailIgnoreCase(request.email())
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(
                request.password(), configuredPasswordHash)) {
            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(
                customer.getCustomerId(),
                customer.getEmail()
        );

        return new LoginResponse(token, "Bearer", expiration);
    }
}