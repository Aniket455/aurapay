package com.finpay.transactionservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.finpay.transactionservice.model.TransactionDTO;
import java.math.BigDecimal;

@Service
public class TransactionListener {
    private static final Logger logger = LoggerFactory.getLogger(TransactionListener.class);

    @Autowired
    private TransactionService transactionService;

    /**
     * Listens to Kafka messages from 'transaction-topic' and processes transactions.
     */
    @KafkaListener(topics = "transaction-topic", groupId = "transaction-group")
    public void listen(String message) {
        logger.info("Received transaction event from Kafka: {}", message);

        try {
            // ✅ Parse message
            String[] parts = message.split(",");
            if (parts.length != 3) {
                logger.error("Invalid transaction message format: {}", message);
                return;
            }

            String senderEmail = parts[0].trim();
            String receiverEmail = parts[1].trim();
            BigDecimal amount = new BigDecimal(parts[2].trim());

            // ✅ Create a TransactionDTO object
            TransactionDTO transactionDTO = new TransactionDTO(senderEmail, receiverEmail, amount, "PENDING");

            // ✅ Process transaction (call Transaction Service)
            processTransaction(transactionDTO);

        } catch (Exception e) {
            logger.error("Error processing transaction event: {}", e.getMessage());
        }
    }

    /**
     * Processes the transaction by calling the TransactionService.
     */
    private void processTransaction(TransactionDTO transactionDTO) {
        logger.info("Processing transaction from {} to {} for amount {}", 
                     transactionDTO.getSenderEmail(), 
                     transactionDTO.getReceiverEmail(), 
                     transactionDTO.getAmount());

        // ✅ Call Transaction Service to handle database updates, validations, etc.
        transactionService.createTransaction(transactionDTO);

        logger.info("Transaction successfully processed.");
    }
}
