package com.finpay.paymentservice.exceptions;

public class PaymentFailedException extends RuntimeException {
	
	public PaymentFailedException(String message){
		super(message);
	}

}
