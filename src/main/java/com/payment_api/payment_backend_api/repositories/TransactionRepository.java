package com.payment_api.payment_backend_api.repositories;

import com.payment_api.payment_backend_api.entities.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

// Get last 10 transactions for a user, newest first
List<Transaction> findByUserIdOrderByCreatedAtDesc(Long userId);
}