package com.enelrith.execonomy.finance.statistics.dto;

import com.enelrith.execonomy.finance.transaction.TransactionCategory;

import java.math.BigDecimal;

public record CategorySpendingDto(TransactionCategory category, BigDecimal spent,
                                  BigDecimal budget, BigDecimal remaining) {
}
