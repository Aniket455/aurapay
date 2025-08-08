package com.finpay.transactionservice.model;

import java.math.BigDecimal;

public class UserBalanceDTO {
    private Long id;
    private String email;
    private BigDecimal balance;

    // Constructors
    public UserBalanceDTO() {}

    public UserBalanceDTO(Long id, String email, BigDecimal balance) {
        this.id = id;
        this.email = email;
        this.balance = balance;
    }

    // Getters
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public BigDecimal getBalance() { return balance; }

    // Setter for balance (if needed)
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
