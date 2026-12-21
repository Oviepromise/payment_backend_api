package com.payment_api.payment_backend_api.controllers;

import com.payment_api.payment_backend_api.dtos.DashboardResponse;
import com.payment_api.payment_backend_api.entities.User;
import com.payment_api.payment_backend_api.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

@Autowired
private UserRepository userRepository;

@GetMapping
public ResponseEntity<?> getDashboard() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    String email = authentication.getName();
    
    User user = userRepository.findByEmail(email)
                        .orElseThrow(() -> new RuntimeException("User not found"));
    
    DashboardResponse response = DashboardResponse.builder()
                                         .userId(user.getId())
                                         .firstName(user.getFirstName())
                                         .lastName(user.getLastName())
                                         .email(user.getEmail())
                                         .accountNumber(user.getAccountNumber())
                                         .balance(user.getBalance())
                                         .profileImageUrl(user.getProfileImageUrl())
                                         .build();
    
    return ResponseEntity.ok(response);
}
}