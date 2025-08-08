package com.finpay.paymentservice.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.retry.annotation.Backoff;

import feign.FeignException;

import com.finpay.paymentservice.exceptions.InsufficientBalanceException;
import com.finpay.paymentservice.exceptions.PaymentFailedException;
import com.finpay.paymentservice.exceptions.UserNotFoundException;
import com.finpay.paymentservice.model.TransactionDTO;
import com.finpay.paymentservice.model.UserDTO;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;

@Service
public class PaymentService {
	private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

	private final UserServiceClient userServiceClient;
	private final TransactionServiceClient transactionServiceClient;
	private final RazorpayClient razorpayClient;

	@Autowired
	public PaymentService(UserServiceClient userServiceClient, TransactionServiceClient transactionServiceClient)
			throws Exception {

		this.userServiceClient = userServiceClient;
		this.transactionServiceClient = transactionServiceClient;
		this.razorpayClient = new RazorpayClient("YOUR_RAZORPAY_KEY", "YOUR_RAZORPAY_SECRET"); // 🔥 Replace with actual
																								// credentials
	}

	/**
	 * Creates a Razorpay order
	 */
	public String createOrder(BigDecimal amount) {
		try {
			BigDecimal amountInPaise = amount.multiply(new BigDecimal(100)); // ✅ Fix: Use multiply method

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise.intValue()); // Convert to int (paise)
			orderRequest.put("currency", "INR");
			orderRequest.put("receipt", "txn_123456");
			orderRequest.put("payment_capture", 1);

			Order order = razorpayClient.orders.create(orderRequest); // ✅ Fix: `orders` in lowercase
			String orderId = (String) order.get("id"); // ✅ Fix: Explicit cast
			logger.info("Razorpay Order Created: {}", orderId);

			return orderId;
		} catch (Exception e) {
			logger.error("Error creating Razorpay order", e);
			throw new RuntimeException("Failed to create order");
		}

	}

	@Transactional
	@Retryable(value = { FeignException.class }, maxAttempts = 3, backoff = @Backoff(delay = 2000))
	public TransactionDTO processPayment(String senderEmail, String receiverEmail, BigDecimal amount) {
		logger.info("Starting payment from {} to {} for amount {}", senderEmail, receiverEmail, amount);

		// Fetch sender & receiver from User Service
		UserDTO sender = userServiceClient.getUserByEmail(senderEmail);
		UserDTO receiver = userServiceClient.getUserByEmail(receiverEmail);

		if (sender == null || receiver == null) {
			logger.error("User not found: Sender={}, Receiver={}", senderEmail, receiverEmail);
			throw new UserNotFoundException("Sender or receiver not found.");
		}

		// Ensure sender has enough balance
		if (sender.getBalance().compareTo(amount) < 0) {
			logger.warn("Insufficient balance for sender: {}", senderEmail);
			throw new InsufficientBalanceException("Insufficient balance");
		}

		// Create Razorpay Order
		String orderId = createOrder(amount);

		// Deduct and add balance
		sender.setBalance(sender.getBalance().subtract(amount));
		receiver.setBalance(receiver.getBalance().add(amount));

		// Update balances via User Service
		userServiceClient.updateUserBalance(sender);
		userServiceClient.updateUserBalance(receiver);

		// Create Transaction via Transaction Service
		TransactionDTO transactionRequest = new TransactionDTO(senderEmail, receiverEmail, amount, "PENDING");
		TransactionDTO savedTransaction = transactionServiceClient.createTransaction(transactionRequest);

		logger.info("Transaction pending: {} | Razorpay Order ID: {}", savedTransaction, orderId);
		return savedTransaction;
	}

	@Recover
	public TransactionDTO recoverPayment(FeignException e, String senderEmail, String receiverEmail,
			BigDecimal amount) {
		logger.error("Transaction failed after multiple attempts for sender: {}", senderEmail, e);
		throw new PaymentFailedException("Payment failed due to service unavailability.");
	}
}
