package com.finpay.transactionservice.model;

import java.math.BigDecimal;

public class TransactionDTO {
    private String senderEmail;
    private String receiverEmail;
    private BigDecimal amount;
    private String status;
	public TransactionDTO() {
	}
	public TransactionDTO(String senderEmail, String receiverEmail, BigDecimal amount, String status) {
		this.senderEmail = senderEmail;
		this.receiverEmail = receiverEmail;
		this.amount = amount;
		this.status = status;
	}
	public String getSenderEmail() {
		return senderEmail;
	}
	public void setSenderEmail(String senderEmail) {
		this.senderEmail = senderEmail;
	}
	public String getReceiverEmail() {
		return receiverEmail;
	}
	public void setReceiverEmail(String receiverEmail) {
		this.receiverEmail = receiverEmail;
	}
	public BigDecimal getAmount() {
		return amount;
	}
	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
    
    
    
}