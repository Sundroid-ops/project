package com.demo.health_dekho_app.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.health_dekho_app.entity.PremiumInstallmentEntity;

public interface PremiumInstallmentRepository 
    extends JpaRepository<PremiumInstallmentEntity, Long>{}
