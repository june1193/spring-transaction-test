package com.example.tx.repository;

import com.example.tx.domain.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Payment 저장소
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {
}


