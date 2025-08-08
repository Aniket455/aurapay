package com.finpay.transactionservice.service;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.finpay.transactionservice.config.FeignConfig;
import com.finpay.transactionservice.model.UserBalanceDTO;

@FeignClient(name = "USER-SERVICE")
public interface UserServiceClient {
    @PutMapping("/api/users/update-balance")
    void updateBalance(@RequestParam String email, @RequestParam BigDecimal amount);
    
    @GetMapping("/api/users/email")
    UserBalanceDTO getUserByEmail(@RequestParam("email") String email);

    @GetMapping("/api/users/has-sufficient-balance")
    boolean hasSufficientBalance(@RequestParam String email, @RequestParam BigDecimal amount);
}
