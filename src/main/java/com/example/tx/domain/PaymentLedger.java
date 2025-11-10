package com.example.tx.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 결제 원장(로그) 엔터티
 *
 * 결제(Payment)가 발생하면 그 사실을 기록하는 간단한 로그 테이블입니다.
 * 트랜잭션으로 Payment와 함께 저장/롤백되는지를 확인하기 위한 용도입니다.
 */
@Entity
public class PaymentLedger {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * 관련 결제 ID (FK 개념, 단순 숫자 저장)
	 */
	@Column(nullable = false)
	private Long paymentId;

	/**
	 * 기록 시각
	 */
	@Column(nullable = false)
	private LocalDateTime loggedAt;

	/**
	 * 기록 내용(간단 설명)
	 */
	@Column(nullable = false, length = 200)
	private String message;

	/**
	 * 결제 금액(스냅샷)
	 */
	@Column(nullable = false)
	private BigDecimal amountSnapshot;

	protected PaymentLedger() {
	}

	public PaymentLedger(Long paymentId, BigDecimal amountSnapshot, String message) {
		this.paymentId = paymentId;
		this.amountSnapshot = amountSnapshot;
		this.message = message;
		this.loggedAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public Long getPaymentId() {
		return paymentId;
	}

	public LocalDateTime getLoggedAt() {
		return loggedAt;
	}

	public String getMessage() {
		return message;
	}

	public BigDecimal getAmountSnapshot() {
		return amountSnapshot;
	}
}


