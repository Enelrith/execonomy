package com.enelrith.execonomy.finance.transaction.dto;

import com.enelrith.execonomy.finance.transaction.TransactionType;
import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

public record AddTransactionRequest(
        @Size(message = "{transaction.description.size}", max = 1000)
        @NotBlank(message = "{transaction.description.notBlank}")
        String description,
        @Size(message = "{transaction.counterparty.size}", min = 1, max = 255)
        String counterparty,
        @NotNull(message = "{transaction.amount.notNull}")
        @Digits(message = "{transaction.amount.digits}", integer = 15, fraction = 2)
        @Positive(message = "{transaction.amount.positive}")
        BigDecimal amount,
        @NotNull(message = "{transaction.type.notNull}")
        TransactionType type,
        @NotNull(message = "{transaction.category.notNull}")
        TransactionCategory category,
        @NotNull(message = "{transaction.occurredAt.notNull}")
        Instant occurredAt) {
  public AddTransactionRequest(String description, String counterparty, BigDecimal amount,
                               TransactionType type, Instant occurredAt) {
    this(description, counterparty, amount, type, TransactionCategory.OTHER, occurredAt);
  }

  public AddTransactionRequest {
    description = description != null ? description.strip() : null;
    counterparty = counterparty != null ? counterparty.strip() : null;
  }
}
