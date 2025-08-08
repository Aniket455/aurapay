package com.finpay.UserService.userservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finpay.UserService.dto.UserRegisteredEvent;

@Service
public class KafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Value("${kafka.topic.user}")
    private String topic;

    public KafkaProducer(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendUserEvent(UserRegisteredEvent event) {
    	 try {
             ObjectMapper mapper = new ObjectMapper();
             String eventJson = mapper.writeValueAsString(event);
             kafkaTemplate.send(topic, eventJson);
         } catch (JsonProcessingException e) {
             System.err.println("Failed to send Kafka message: " + e.getMessage());
         }   
    	 
    }
    
    
}
