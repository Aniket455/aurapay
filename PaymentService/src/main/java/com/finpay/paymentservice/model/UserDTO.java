package com.finpay.paymentservice.model;

import java.math.BigDecimal;

public class UserDTO {
    private String email;
    private BigDecimal balance;
	public UserDTO(String email, BigDecimal balance) {
		this.email = email;
		this.balance = balance;
	}
	public UserDTO() {
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public BigDecimal getBalance() {
		return balance;
	}
	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}
    
    
    
}