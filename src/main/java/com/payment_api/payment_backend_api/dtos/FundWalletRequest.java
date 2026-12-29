package com.payment_api.payment_backend_api.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class FundWalletRequest {

@NotNull(message = "Amount is required")
@DecimalMin(value = "0.01", message = "Minimum funding amount is 0.01")
private BigDecimal amount;
}