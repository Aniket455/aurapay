package com.finpay.transactionservice.exceptions;
public class IllegalTransactionStateException extends RuntimeException {
    public IllegalTransactionStateException(String message) { super(message); }
}
