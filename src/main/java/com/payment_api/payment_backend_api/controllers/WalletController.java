package com.payment_api.payment_backend_api.controllers;

import com.payment_api.payment_backend_api.dtos.FundWalletRequest;
import com.payment_api.payment_backend_api.entities.Transaction;
import com.payment_api.payment_backend_api.entities.TransactionType;
import com.payment_api.payment_backend_api.entities.User;
import com.payment_api.payment_backend_api.repositories.TransactionRepository;
import com.payment_api.payment_backend_api.repositories.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/wallet")
public class WalletController {

@Autowired
private UserRepository userRepository;

@Autowired
private TransactionRepository transactionRepository; // ✅ Added this

@PostMapping("/fund")
public ResponseEntity<?> fundWallet(@Valid @RequestBody FundWalletRequest request,
                                    Authentication authentication) {
    String email = authentication.getName();
    
    User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User not found"));
    
    // 1. Fund the wallet
    user.fundWallet(request.getAmount());
    userRepository.save(user);
    
    // 2. ✅ Auto-create and save the transaction record
    Transaction transaction = Transaction.builder()
                                      .user(user)
                                      .amount(request.getAmount())
                                      .type(TransactionType.FUND_WALLET)
                                      .balanceAfter(user.getBalance())
                                      .build();
    transactionRepository.save(transaction);
    
    Map<String, Object> response = new HashMap<>();
    response.put("message", "Wallet funded successfully");
    response.put("accountNumber", user.getAccountNumber());
    response.put("newBalance", user.getBalance());
    
    return ResponseEntity.ok(response);
}

// 3. ✅ New Endpoint to get transaction history
@GetMapping("/transactions")
public ResponseEntity<?> getTransactions(Authentication authentication) {
    String email = authentication.getName();
    
    User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User not found"));
    
    List<Transaction> transactions = transactionRepository
                                             .findByUserIdOrderByCreatedAtDesc(user.getId());
    
    return ResponseEntity.ok(transactions);
}
}