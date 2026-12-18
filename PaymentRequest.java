package com.nithin.ledger.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record PaymentRequest(
    @NotBlank(message = "Idempotency key is required") String idempotencyKey,
    @NotBlank(message = "Source account is required") String sourceAccount,
    @NotBlank(message = "Target account is required") String targetAccount,
    @NotNull @DecimalMin(value = "0.01", message = "Amount must be greater than zero") BigDecimal amount
) {}
