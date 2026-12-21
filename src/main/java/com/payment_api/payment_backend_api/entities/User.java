package com.payment_api.payment_backend_api.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Random;

@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@Column(nullable = false)
private String firstName;

@Column(nullable = false)
private String lastName;

@Column(nullable = false, unique = true)
private String email;

@Column(nullable = false)
private String phoneNumber;

@Column(nullable = false)
private String password;

// ✅ NEW FIELDS FOR DASHBOARD
@Column(unique = true, nullable = false)
private String accountNumber;

@Column(nullable = false)
private BigDecimal balance;

private String profileImageUrl;

@CreationTimestamp
@Column(name = "created_at", updatable = false)
private LocalDateTime createdAt;

@UpdateTimestamp
@Column(name = "updated_at")
private LocalDateTime updatedAt;

// ✅ AUTO-GENERATE ACCOUNT NUMBER ON FIRST SAVE
@PrePersist
protected void onCreate() {
    if (this.accountNumber == null) {
        this.accountNumber = generateUniqueAccountNumber();
    }
    if (this.balance == null) {
        this.balance = BigDecimal.ZERO;
    }
    this.createdAt = LocalDateTime.now();
    this.updatedAt = LocalDateTime.now();
}

@PreUpdate
protected void onUpdate() {
    this.updatedAt = LocalDateTime.now();
}

private String generateUniqueAccountNumber() {
    // Generates a 10-digit random number starting with '2'
    return "2" + String.format("%09d", new Random().nextInt(1_000_000_000));
}
}