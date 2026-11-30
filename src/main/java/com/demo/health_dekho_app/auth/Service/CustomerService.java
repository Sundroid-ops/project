package com.demo.health_dekho_app.auth.Service;

import com.demo.health_dekho_app.auth.DTO.SignupRequest;
import com.demo.health_dekho_app.auth.DTO.SignupResponse;
import com.demo.health_dekho_app.entity.CustomerEntity;
import com.demo.health_dekho_app.repository.CustomerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional
    public SignupResponse registerCustomer(
            SignupRequest request) {

        if (customerRepository.existsByEmailIgnoreCase(request.email())) {
            throw new IllegalArgumentException(
                    "Email is already registered"
            );
        }

        CustomerEntity customer = new CustomerEntity();

        customer.setCustomerName(request.customerName());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        customer.setPhoneNumber(request.phoneNumber());

        CustomerEntity savedCustomer = customerRepository.save(customer);

        return new SignupResponse(
                savedCustomer.getCustomerId(),
                savedCustomer.getCustomerName(),
                savedCustomer.getEmail(),
                "Registration successful. You can now log in."
        );
    }
}
