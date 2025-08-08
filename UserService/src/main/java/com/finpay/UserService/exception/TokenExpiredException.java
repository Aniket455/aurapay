package com.finpay.UserService.exception;


public class TokenExpiredException extends Exception {
	
	public TokenExpiredException(String Message) {
		super(Message);
	}

}
