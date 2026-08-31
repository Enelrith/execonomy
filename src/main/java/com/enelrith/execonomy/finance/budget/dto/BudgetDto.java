package com.enelrith.execonomy.finance.budget.dto;

import com.enelrith.execonomy.finance.transaction.TransactionCategory;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetDto(Long id, LocalDate month, TransactionCategory category, BigDecimal amount) {
}
