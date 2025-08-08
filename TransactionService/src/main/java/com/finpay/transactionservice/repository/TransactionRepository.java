package com.finpay.transactionservice.repository;

import com.finpay.transactionservice.model.Transaction;
import com.finpay.transactionservice.model.TransactionStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findBySenderEmailOrReceiverEmail(String senderEmail, String receiverEmail);
    
    List<Transaction> findBySenderEmailOrReceiverEmailAndAmountBetween(
            String senderEmail, String receiverEmail, BigDecimal minAmount, BigDecimal maxAmount
        );
    
    
    Page<Transaction> findBySenderEmailOrReceiverEmail(String senderEmail, String receiverEmail, Pageable pageable);
    @Query("SELECT t FROM Transaction t WHERE (t.senderEmail = :email OR t.receiverEmail = :email) AND t.status = :status")
    Page<Transaction> findBySenderEmailOrReceiverEmailAndStatus(@Param("email") String email, @Param("status") TransactionStatus status, Pageable pageable);

}
