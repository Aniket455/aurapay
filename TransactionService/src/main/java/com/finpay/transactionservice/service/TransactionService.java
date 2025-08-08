package com.finpay.transactionservice.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.finpay.transactionservice.exceptions.CustomException;
import com.finpay.transactionservice.exceptions.IllegalTransactionStateException;
import com.finpay.transactionservice.exceptions.InsufficientBalanceException;
import com.finpay.transactionservice.exceptions.RefundFailedException;
import com.finpay.transactionservice.exceptions.TransactionNotFoundException;
import com.finpay.transactionservice.model.Transaction;
import com.finpay.transactionservice.model.TransactionDTO;
import com.finpay.transactionservice.model.TransactionStatus;
import com.finpay.transactionservice.model.UserBalanceDTO;
import com.finpay.transactionservice.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.transaction.Transactional;

@Service
public class TransactionService {
	
    private static final Logger logger = LoggerFactory.getLogger(TransactionService.class);


	@Autowired
	private TransactionRepository transactionRepository;

	@Autowired
	private UserServiceClient userServiceClient;
	
	public Transaction createTransaction(TransactionDTO transactionDTO) {
	    return createTransaction(transactionDTO.getSenderEmail(), 
	                             transactionDTO.getReceiverEmail(), 
	                             transactionDTO.getAmount());
	}


	public Transaction createTransaction(String senderEmail, String receiverEmail, BigDecimal amount) {
		// 🟢 Fetch user balance details
		UserBalanceDTO sender = userServiceClient.getUserByEmail(senderEmail);
		UserBalanceDTO receiver = userServiceClient.getUserByEmail(receiverEmail);

		// 🔴 Check if sender has enough balance
		if (sender.getBalance().compareTo(amount) < 0) {
			throw new RuntimeException("Insufficient balance");
		}

		// 🔄 Create transaction with PENDING status
		Transaction transaction = new Transaction(senderEmail, receiverEmail, amount, TransactionStatus.PENDING);
		transaction = transactionRepository.save(transaction);

		try {
			// 🔄 Update balances in User Service
//			userServiceClient.updateBalance(sender.getEmail(), sender.getBalance().subtract(amount));
//			userServiceClient.updateBalance(receiver.getEmail(), receiver.getBalance().add(amount));
			userServiceClient.updateBalance(sender.getEmail(), amount.negate()); // Deduct sender
			userServiceClient.updateBalance(receiver.getEmail(), amount); // Credit receiver

			// ✅ Mark transaction as SUCCESS
			transaction.setStatus(TransactionStatus.SUCCESS);
			return transactionRepository.save(transaction);

		} catch (Exception e) {
			// ❌ If balance update fails, mark as FAILED
			transaction.setStatus(TransactionStatus.FAILED);
			transactionRepository.save(transaction);
			throw new RuntimeException("Transaction failed: " + e.getMessage());
		}
	}

	@Transactional // Ensures local atomicity
	public Transaction refundTransaction(Long transactionId) {
		Transaction transaction = transactionRepository.findById(transactionId)
				.orElseThrow(() -> new TransactionNotFoundException("Transaction not found"));

		if (transaction.getStatus() != TransactionStatus.SUCCESS) {
			throw new IllegalTransactionStateException("Only successful transactions can be refunded");
		}

		BigDecimal amount = transaction.getAmount();

		// 🟢 Ensure receiver has enough balance to refund
		if (!userServiceClient.hasSufficientBalance(transaction.getReceiverEmail(), amount)) {
			throw new InsufficientBalanceException("Receiver does not have enough balance for refund");
		}

		try {
			// 🔄 Reverse the transaction: Deduct from receiver, credit to sender
			userServiceClient.updateBalance(transaction.getReceiverEmail(), amount.negate());
			userServiceClient.updateBalance(transaction.getSenderEmail(), amount);

			// ✅ Mark as REFUNDED
			transaction.setStatus(TransactionStatus.REFUNDED);
			return transactionRepository.save(transaction);

		} catch (Exception e) {
			throw new RefundFailedException("Refund failed: " + e.getMessage());
		}
	}

	public Optional<Transaction> getTransactionById(Long transactionId) {
		return transactionRepository.findById(transactionId);
	}

	public Transaction updateTransactionStatus(Long transactionId, TransactionStatus status) {
		Transaction transaction = transactionRepository.findById(transactionId)
				.orElseThrow(() -> new RuntimeException("Transaction not found"));

		transaction.setStatus(status);
		return transactionRepository.save(transaction);
	}

	public List<Transaction> getUserTransactions(Long userId, String email, BigDecimal minAmount,
			BigDecimal maxAmount) {
		return transactionRepository.findBySenderEmailOrReceiverEmailAndAmountBetween(email, email, minAmount,
				maxAmount);
	}
	

    public Map<String, Object> getTransactionHistory(String email, int page, int size, TransactionStatus status) {
        if (email == null || email.isEmpty()) {
            logger.warn("Invalid email provided for transaction history");
            throw new CustomException("Email cannot be empty", HttpStatus.BAD_REQUEST);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("timestamp").descending());
        Page<Transaction> transactionPage;

        if (status != null) {
            transactionPage = transactionRepository.findBySenderEmailOrReceiverEmailAndStatus(
                email, status, pageable);
        } else {
            transactionPage = transactionRepository.findBySenderEmailOrReceiverEmail(email, email, pageable);
        }

        if (transactionPage.isEmpty()) {
            logger.warn("No transactions found for email: {}", email);
            throw new CustomException("No transactions found for this email", HttpStatus.NOT_FOUND);
        }

        logger.info("Transaction history retrieved for email: {}, total transactions: {}", email, transactionPage.getTotalElements());

        Map<String, Object> response = new HashMap<>();
        response.put("transactions", transactionPage.getContent());
        response.put("currentPage", transactionPage.getNumber());
        response.put("totalItems", transactionPage.getTotalElements());
        response.put("totalPages", transactionPage.getTotalPages());
        return response;
    }

//	public Transaction createTransaction(String senderEmail, String receiverEmail, BigDecimal amount) {
//    if (amount.compareTo(BigDecimal.ZERO) <= 0) {
//        throw new IllegalArgumentException("Transaction amount must be positive.");
//    }
//
//    if (senderEmail.equals(receiverEmail)) {
//        throw new IllegalArgumentException("Sender and receiver cannot be the same.");
//    }
//
//    Transaction transaction = new Transaction();
//    transaction.setSenderEmail(senderEmail);
//    transaction.setReceiverEmail(receiverEmail);
//    transaction.setAmount(amount);
//    transaction.setStatus(TransactionStatus.PENDING);
//
//    return transactionRepository.save(transaction);
//}

//	public Transaction refundTransaction(Long transactionId) {
//	Optional<Transaction> optionalTransaction = transactionRepository.findById(transactionId);
//
//	if (!optionalTransaction.isPresent()) {  // ✅ Correct for Java 1.8
//		throw new RuntimeException("Transaction not found");
//	}
//
//	Transaction transaction = optionalTransaction.get();
//
//	if (!transaction.getStatus().equals(TransactionStatus.SUCCESS)) {
//		throw new RuntimeException("Only completed transactions can be refunded");
//	}
//
//	// Reverse the transaction
//	transaction.setStatus(TransactionStatus.REFUNDED);
//	transactionRepository.save(transaction);
//
//	return transaction;
//}


//public Transaction refundTransaction(Long transactionId) {
//    logger.info("Processing refund for transaction ID: {}", transactionId);
//
//    Optional<Transaction> optionalTransaction = transactionRepository.findById(transactionId);
//    
//    if (!optionalTransaction.isPresent()) {
//        logger.error("Transaction ID {} not found", transactionId);
//        throw new RuntimeException("Transaction not found");
//    }
//
//    Transaction transaction = optionalTransaction.get();
//
//    if (!transaction.getStatus().equals(TransactionStatus.SUCCESS)) {
//        logger.warn("Transaction ID {} is not completed, cannot refund", transactionId);
//        throw new RuntimeException("Only completed transactions can be refunded");
//    }
//
//    logger.info("Refunding amount {} from {} to {}", transaction.getAmount(),
//            transaction.getReceiverEmail(), transaction.getSenderEmail());
//
//    userServiceClient.updateBalance(transaction.getReceiverEmail(), transaction.getAmount().negate());
//    userServiceClient.updateBalance(transaction.getSenderEmail(), transaction.getAmount());
//
//    transaction.setStatus(TransactionStatus.REFUNDED);
//    transactionRepository.save(transaction);
//
//    logger.info("Transaction ID {} refunded successfully", transactionId);
//    return transaction;
//}

}
