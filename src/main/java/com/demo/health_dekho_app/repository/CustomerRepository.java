package com.demo.health_dekho_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.health_dekho_app.entity.CustomerEntity;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Long> {

    Optional<CustomerEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);
}
