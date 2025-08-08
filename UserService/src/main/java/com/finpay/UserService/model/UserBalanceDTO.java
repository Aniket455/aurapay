package com.finpay.UserService.model;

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

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
