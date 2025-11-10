package com.example.tx.web.dto;

import java.math.BigDecimal;

/**
 * 결제 요청 DTO
 */
public class PaymentRequest {
	private BigDecimal amount;
	private String userId;
	/**
	 * true면 중간에 예외를 강제로 발생시켜 롤백/부분커밋을 관찰
	 */
	private boolean failAfterPayment;

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public boolean isFailAfterPayment() {
		return failAfterPayment;
	}

	public void setFailAfterPayment(boolean failAfterPayment) {
		this.failAfterPayment = failAfterPayment;
	}
}


