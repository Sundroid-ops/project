package com.demo.health_dekho_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.health_dekho_app.entity.PremiumPaymentEntity;

public interface PremiumPaymentRepository 
    extends JpaRepository<PremiumPaymentEntity, Long>{}
