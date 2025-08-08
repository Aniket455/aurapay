package com.finpay.paymentservice.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.finpay.paymentservice.model.UserDTO;

@FeignClient(name = "USER-SERVICE")
public interface UserServiceClient {
	@GetMapping("/email/{email}")
    UserDTO getUserByEmail(@PathVariable String email);

    @PutMapping("/update-balance")
    void updateUserBalance(@RequestBody UserDTO user);
}
