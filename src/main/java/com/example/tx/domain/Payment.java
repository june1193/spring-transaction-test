package com.example.tx.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 결제 엔터티
 *
 * 트랜잭션 데모를 위해 간단한 필드만 구성했습니다.
 */
@Entity
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * 결제 금액
	 */
	@Column(nullable = false)
	private BigDecimal amount;

	/**
	 * 결제한 사용자 아이디(데모 용)
	 */
	@Column(nullable = false, length = 50)
	private String userId;

	/**
	 * 결제 시각
	 */
	@Column(nullable = false)
	private LocalDateTime paidAt;

	protected Payment() {
	}

	public Payment(BigDecimal amount, String userId) {
		this.amount = amount;
		this.userId = userId;
		this.paidAt = LocalDateTime.now();
	}

	public Long getId() {
		return id;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public String getUserId() {
		return userId;
	}

	public LocalDateTime getPaidAt() {
		return paidAt;
	}
}


