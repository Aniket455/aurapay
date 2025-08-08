package com.finpay.UserService.model;

import java.math.BigDecimal;

import javax.annotation.Generated;
import javax.persistence.*;


@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    private String email;
    
    @Column(columnDefinition = "DECIMAL(10,2) DEFAULT 0.00")
    private BigDecimal balance; // Ensure this field exists


    private String password;

    @Enumerated(EnumType.STRING)
    private Role role;

    // Default Constructor (for JPA)
    public User() {
    }

    // Parameterized Constructor
   

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public User(Long id, String username, String email, BigDecimal balance, String password, Role role) {
		super();
		this.id = id;
		this.username = username;
		this.email = email;
		this.balance = balance;
		this.password = password;
		this.role = role;
	}

	public BigDecimal getBalance() {
		return balance;
	}

	public void setBalance(BigDecimal balance) {
		this.balance = balance;
	}

	public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    // Builder Class
    // Builder Class
    public static class Builder {
        private Long id;
        private String username;
        private String email;
        private String password;
        private BigDecimal balance;
        private Role role;  // Changed from String to Role

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder username(String username) {
            this.username = username;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }
        
        public Builder balance(BigDecimal balance) {
            this.balance = balance;
            return this;
        }

        public Builder password(String password) {
            this.password = password;
            return this;
        }

        public Builder role(Role role) {  // Fixed parameter type
            this.role = role;
            return this;
        }

        public User build() {
            return new User(id, username, email, balance, password, role);
        }
    }
}
