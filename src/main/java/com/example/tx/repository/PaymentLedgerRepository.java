package com.example.tx.repository;

import com.example.tx.domain.PaymentLedger;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * PaymentLedger 저장소
 */
public interface PaymentLedgerRepository extends JpaRepository<PaymentLedger, Long> {
}


