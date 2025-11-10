package com.example.tx.web;

import com.example.tx.domain.Payment;
import com.example.tx.domain.PaymentLedger;
import com.example.tx.repository.PaymentLedgerRepository;
import com.example.tx.repository.PaymentRepository;
import com.example.tx.service.PaymentService;
import com.example.tx.web.dto.PaymentRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 결제 데모용 컨트롤러
 *
 * - POST /payments/tx: 트랜잭션으로 결제 + 원장 기록
 * - POST /payments/no-tx: 트랜잭션 없이 각자 저장(부분 커밋 관찰)
 * - GET /payments: 결제 목록
 * - GET /ledgers: 원장(로그) 목록
 */
@RestController
@RequestMapping("/payments")
public class PaymentController {

	private final PaymentService paymentService;
	private final PaymentRepository paymentRepository;
	private final PaymentLedgerRepository paymentLedgerRepository;

	public PaymentController(PaymentService paymentService,
							 PaymentRepository paymentRepository,
							 PaymentLedgerRepository paymentLedgerRepository) {
		this.paymentService = paymentService;
		this.paymentRepository = paymentRepository;
		this.paymentLedgerRepository = paymentLedgerRepository;
	}

	/**
	 * 트랜잭션으로 묶어 처리
	 */
	@PostMapping("/tx")
	public ResponseEntity<Long> payTransactional(@RequestBody PaymentRequest request) {
		Long id = paymentService.processPaymentTransactional(
				request.getAmount(),
				request.getUserId(),
				request.isFailAfterPayment()
		);
		return ResponseEntity.ok(id);
	}

	/**
	 * 트랜잭션 없이 처리(부분 커밋 가능)
	 */
	@PostMapping("/no-tx")
	public ResponseEntity<Long> payNonTransactional(@RequestBody PaymentRequest request) {
		Long id = paymentService.processPaymentNonTransactional(
				request.getAmount(),
				request.getUserId(),
				request.isFailAfterPayment()
		);
		return ResponseEntity.ok(id);
	}

	/**
	 * 저장된 결제 목록 조회
	 */
	@GetMapping
	public ResponseEntity<List<Payment>> findPayments() {
		return ResponseEntity.ok(paymentRepository.findAll());
	}

	/**
	 * 저장된 원장(로그) 목록 조회
	 */
	@GetMapping("/ledgers")
	public ResponseEntity<List<PaymentLedger>> findLedgers() {
		return ResponseEntity.ok(paymentLedgerRepository.findAll());
	}
}


