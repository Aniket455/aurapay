package com.finpay.UserService.exception;

public class TokenRefreshException extends RuntimeException{

	public TokenRefreshException(String message) {
		super(message);
	}
}
