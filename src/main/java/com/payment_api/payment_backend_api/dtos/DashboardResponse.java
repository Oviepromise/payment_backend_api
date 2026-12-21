package com.payment_api.payment_backend_api.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponse {
private Long userId;
private String firstName;
private String lastName;
private String email;
private String accountNumber;
private BigDecimal balance;
private String profileImageUrl;
}