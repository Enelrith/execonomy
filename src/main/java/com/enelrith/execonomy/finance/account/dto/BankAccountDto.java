package com.enelrith.execonomy.finance.account.dto;

import com.enelrith.execonomy.finance.account.CurrencyCode;

import java.math.BigDecimal;
import java.time.Instant;

public record BankAccountDto(Long id, Instant createdAt, Instant updatedAt, String name, BigDecimal balance,
                             CurrencyCode currency) {
}