package com.finpay.transactionservice.controller;

import com.finpay.transactionservice.exceptions.InsufficientBalanceException;
import com.finpay.transactionservice.exceptions.TransactionNotFoundException;
import com.finpay.transactionservice.model.Transaction;
import com.finpay.transactionservice.model.TransactionStatus;
import com.finpay.transactionservice.service.TransactionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

//@RestController
//@RequestMapping("/api/transactions")
//public class TransactionController {
//
//    @Autowired
//    private TransactionService transactionService;
//
//    @PostMapping("/create")
//    public ResponseEntity<Transaction> createTransaction(
//            @RequestParam String senderEmail,
//            @RequestParam String receiverEmail,
//            @RequestParam BigDecimal amount) {
//    	Transaction transaction = transactionService.createTransaction(senderEmail, receiverEmail, amount);
////        Transaction transaction = transactionService.createTransaction(senderEmail, receiverEmail, amount);
//        return ResponseEntity.ok(transaction);
//    }
//
//    @GetMapping("/user")
//    public ResponseEntity<List<Transaction>> getUserTransactions(
//        @RequestParam Long userId, 
//        @RequestParam String email, 
//        @RequestParam(required = false) BigDecimal minAmount, 
//        @RequestParam(required = false) BigDecimal maxAmount
//    ) {
//        List<Transaction> transactions = transactionService.getUserTransactions(userId, email, minAmount, maxAmount);
//        return ResponseEntity.ok(transactions);
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
//        Optional<Transaction> transaction = transactionService.getTransactionById(id);
//        return transaction.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
//    }
//
//    @PutMapping("/{id}/status")
//    public ResponseEntity<Transaction> updateTransactionStatus(
//            @PathVariable Long id, @RequestParam TransactionStatus status) {
//        Transaction updatedTransaction = transactionService.updateTransactionStatus(id, status);
//        return ResponseEntity.ok(updatedTransaction);
//    }
//    
//    @PutMapping("/{id}/refund")
//    public ResponseEntity<Transaction> refundTransaction(@PathVariable Long id) {
//        Transaction transaction = transactionService.refundTransaction(id);
//        return ResponseEntity.ok(transaction);
//    }
//
//}

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
	
    private static final Logger logger = LoggerFactory.getLogger(TransactionController.class);


    @Autowired
    private TransactionService transactionService;

    @PostMapping("/create")
    public ResponseEntity<?> createTransaction(
            @RequestParam String senderEmail,
            @RequestParam String receiverEmail,
            @RequestParam BigDecimal amount) {
        
        if (senderEmail == null || senderEmail.isEmpty() || receiverEmail == null || receiverEmail.isEmpty()) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Sender and Receiver email must be provided.");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Amount must be greater than zero.");
            return ResponseEntity.badRequest().body(errorResponse);
        }

        try {
            Transaction transaction = transactionService.createTransaction(senderEmail, receiverEmail, amount);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Transaction created successfully.");
            response.put("transaction", transaction);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Transaction failed.");
            errorResponse.put("details", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getTransactionById(@PathVariable Long id) {
        try {
            Optional<Transaction> transaction = transactionService.getTransactionById(id);
            if (transaction.isPresent()) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Transaction found.");
                response.put("transaction", transaction.get());
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("message", "Transaction not found.");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
            }
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Invalid request.");
            errorResponse.put("details", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PutMapping("/{id}/refund")
    public ResponseEntity<?> refundTransaction(@PathVariable Long id) {
        try {
            Transaction transaction = transactionService.refundTransaction(id);

            // ✅ Use HashMap instead of Map.of()
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Transaction refunded successfully.");
            response.put("transaction", transaction);

            return ResponseEntity.ok(response);
        } catch (InsufficientBalanceException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        } catch (TransactionNotFoundException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Refund failed: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getTransactionHistory(
            @RequestParam String email,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TransactionStatus status) {

        logger.info("Fetching transaction history for email: {}", email);

        Map<String, Object> response = transactionService.getTransactionHistory(email, page, size, status);
        
        logger.info("Transaction history retrieved successfully for email: {}", email);
        return ResponseEntity.ok(response);
    }

 
}

