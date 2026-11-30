package com.demo.health_dekho_app.auth.Service;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.demo.health_dekho_app.auth.Security.JwtAuthenticationFilter.AuthenticatedCustomer;

@Service
public class CurrentUserService {

    private Authentication getAuthentication() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof AuthenticatedCustomer)) {

            throw new AuthenticationCredentialsNotFoundException(
                    "Customer is not authenticated"
            );
        }

        return authentication;
    }

    public Long getCurrentCustomerId() {

        AuthenticatedCustomer customer =
                (AuthenticatedCustomer) getAuthentication().getPrincipal();

        return customer.customerId();
    }

    public String getCurrentCustomerEmail() {

        AuthenticatedCustomer customer =
                (AuthenticatedCustomer) getAuthentication().getPrincipal();

        return customer.email();
    }
}