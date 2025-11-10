package com.example.tx.service;

import com.example.tx.domain.Payment;
import com.example.tx.domain.PaymentLedger;
import com.example.tx.repository.PaymentLedgerRepository;
import com.example.tx.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 결제 비즈니스 로직
 *
 * - processPaymentTransactional: 한 트랜잭션으로 결제 + 원장 동시 처리
 * - processPaymentNonTransactional: 트랜잭션 없이 각각 저장(부분 커밋 발생 가능)
 */
@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final PaymentLedgerRepository paymentLedgerRepository;

	public PaymentService(PaymentRepository paymentRepository,
						  PaymentLedgerRepository paymentLedgerRepository) {
		this.paymentRepository = paymentRepository;
		this.paymentLedgerRepository = paymentLedgerRepository;
	}

	/**
	 * 트랜잭션 O: 결제와 원장 기록이 하나의 트랜잭션으로 묶입니다.
	 * 예외가 발생하면 둘 다 롤백됩니다.
	 */
	@Transactional
	public Long processPaymentTransactional(BigDecimal amount, String userId, boolean failAfterPayment) {
		// 1) 결제 저장
		Payment payment = paymentRepository.save(new Payment(amount, userId));

		// 2) 원장 기록 저장
		PaymentLedger ledger = new PaymentLedger(
				payment.getId(),
				payment.getAmount(),
				"결제 완료(트랜잭션): user=" + userId
		);
		paymentLedgerRepository.save(ledger);

		// 3) 조건에 따라 예외 던지기 → 모든 저장이 롤백되는지 확인
		if (failAfterPayment) {
			throw new IllegalStateException("강제 예외 발생(트랜잭션) → 전체 롤백 예상");
		}
		return payment.getId();
	}

	/**
	 * 트랜잭션 X: 각 저장소 호출이 자체 트랜잭션 단위로 커밋될 수 있어
	 * 중간 예외 발생 시 '부분 커밋'이 발생할 수 있습니다.
	 *
	 * 주의: Spring Data JPA는 기본적으로 write 메서드에 @Transactional이 적용됩니다.
	 * 따라서 서비스 메서드에 트랜잭션이 없으면 저장소 호출 단위로 커밋될 수 있습니다.
	 */
	public Long processPaymentNonTransactional(BigDecimal amount, String userId, boolean failAfterPayment) {
		// 1) 결제 저장(개별 트랜잭션 커밋 가능)
		Payment payment = paymentRepository.save(new Payment(amount, userId));

		// 2) 조건에 따라 예외 던지기 → 이 경우 원장 기록은 저장되지 않지만 결제는 이미 커밋되었을 수 있음
		if (failAfterPayment) {
			throw new IllegalStateException("강제 예외 발생(비트랜잭션) → 부분 커밋 가능");
		}

		// 3) 원장 기록 저장(개별 트랜잭션 커밋 가능)
		PaymentLedger ledger = new PaymentLedger(
				payment.getId(),
				payment.getAmount(),
				"결제 완료(비트랜잭션): user=" + userId
		);
		paymentLedgerRepository.save(ledger);

		return payment.getId();
	}
}


