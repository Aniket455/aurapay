package com.finpay.UserService.userservice;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.finpay.UserService.model.Transaction;

@FeignClient(name = "TRANSACTION-SERVICE")
public interface TransactionServiceClient {

    @GetMapping("/api/transactions/user")
    List<Transaction> getUserTransactions(
        @RequestParam("userId") Long userId, 
        @RequestParam("email") String email, 
        @RequestParam("minAmount") BigDecimal minAmount, 
        @RequestParam("maxAmount") BigDecimal maxAmount
    );

    @PutMapping("/transactions/{id}/refund")
    ResponseEntity<Transaction> refundTransaction(@PathVariable("id") Long id);
}

