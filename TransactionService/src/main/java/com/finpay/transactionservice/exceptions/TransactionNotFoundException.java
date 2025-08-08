package com.finpay.transactionservice.exceptions;
public class TransactionNotFoundException extends RuntimeException {
    public TransactionNotFoundException(String message) { super(message); }
}

