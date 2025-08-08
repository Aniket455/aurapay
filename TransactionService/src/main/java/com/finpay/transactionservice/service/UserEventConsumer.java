package com.finpay.transactionservice.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.finpay.transactionservice.model.UserRegisteredEvent;

@Component
public class UserEventConsumer {

    @KafkaListener(topics = "${kafka.topic.user}", groupId = "transaction-group")
    public void consumeUserEvent(String eventJson) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            UserRegisteredEvent event = mapper.readValue(eventJson, UserRegisteredEvent.class);
            System.out.println("Received new user event: " + event.getUsername() + ", email: " + event.getEmail());
            // Optional: process or save user info for transaction service
        } catch (Exception e) {
            System.err.println("Failed to process user event: " + e.getMessage());
        }
    }
}
