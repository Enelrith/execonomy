package com.enelrith.execonomy.finance.budget.dto;

import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SetBudgetRequest(
        @NotNull(message = "{budget.month.notNull}")
        LocalDate month,
        @NotNull(message = "{budget.category.notNull}")
        TransactionCategory category,
        @NotNull(message = "{budget.amount.notNull}")
        @Digits(message = "{budget.amount.digits}", integer = 15, fraction = 2)
        @Positive(message = "{budget.amount.positive}")
        BigDecimal amount) {
    public SetBudgetRequest {
        month = month != null ? month.withDayOfMonth(1) : null;
    }
}
