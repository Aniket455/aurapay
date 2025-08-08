package com.finpay.UserService.model;

import java.time.Instant;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OneToOne;
import javax.persistence.Table;

import com.finpay.UserService.model.User.Builder;

@Entity
@Table(name = "refresh_token")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String token;

    @OneToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    private Instant expiryDate;
    
    

	public RefreshToken() {
	}

	public RefreshToken(Long id, String token, User user, Instant expiryDate) {
		this.id = id;
		this.token = token;
		this.user = user;
		this.expiryDate = expiryDate;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Instant getExpiryDate() {
		return expiryDate;
	}

	public void setExpiryDate(Instant expiryDate) {
		this.expiryDate = expiryDate;
	}
    
	 public static class Builder {
	        private Long id;
	        private String token;
	        private User user;
	        private Instant expiryDate;

	        public Builder id(Long id) {
	            this.id = id;
	            return this;
	        }

	        public Builder token(String token) {
	            this.token = token;
	            return this;
	        }

	        public Builder user(User user) {
	            this.user = user;
	            return this;
	        }

	        public Builder expiryDate(Instant expiryDate) {
	            this.expiryDate = expiryDate;
	            return this;
	        }

	        public RefreshToken build() {
	            return new RefreshToken(id, token, user, expiryDate);
	        }
	    }
}
