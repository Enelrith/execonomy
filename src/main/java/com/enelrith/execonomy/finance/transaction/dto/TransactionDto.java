package com.enelrith.execonomy.finance.transaction.dto;

import com.enelrith.execonomy.finance.transaction.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionDto(Long id, String description, String counterparty, BigDecimal amount, TransactionType type,
                             Instant occurredAt) {
}