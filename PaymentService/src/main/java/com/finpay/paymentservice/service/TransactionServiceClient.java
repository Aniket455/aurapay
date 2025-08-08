package com.finpay.paymentservice.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.finpay.paymentservice.model.TransactionDTO;

@FeignClient(name = "TRANSACTION-SERVICE")
public interface TransactionServiceClient {
    @PostMapping("/create")
    TransactionDTO createTransaction(@RequestBody TransactionDTO request);}
