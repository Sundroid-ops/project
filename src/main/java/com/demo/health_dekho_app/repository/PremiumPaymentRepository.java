package com.demo.health_dekho_app.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.demo.health_dekho_app.entity.PremiumPaymentEntity;

public interface PremiumPaymentRepository
        extends JpaRepository<PremiumPaymentEntity, Long> {

    @Query("""
        SELECT pp
        FROM PremiumPaymentEntity pp
        JOIN FETCH pp.installment pi
        JOIN FETCH pi.policy cp
        JOIN FETCH cp.product ip
        WHERE cp.customer.customerId = :customerId
        ORDER BY pp.createdAt DESC
        """)
    List<PremiumPaymentEntity> findPaymentsByCustomerId(
            @Param("customerId") Long customerId
    );
}