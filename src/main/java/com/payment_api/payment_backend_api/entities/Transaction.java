package com.payment_api.payment_backend_api.entities;

import com.fasterxml.jackson.annotation.JsonIgnore; // ✅ Added this import
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

@ManyToOne(fetch = FetchType.LAZY)
@JoinColumn(name = "user_id", nullable = false)
@JsonIgnore // ✅ Added this to prevent the "no Session" error
private User user;

@Column(nullable = false)
private BigDecimal amount;

@Enumerated(EnumType.STRING)
@Column(nullable = false)
private TransactionType type;

@Column(nullable = false)
private BigDecimal balanceAfter;

@CreationTimestamp
@Column(name = "created_at", updatable = false)
private LocalDateTime createdAt;
}