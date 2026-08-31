package com.enelrith.execonomy.finance.statistics;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.budget.Budget;
import com.enelrith.execonomy.finance.budget.BudgetRepository;
import com.enelrith.execonomy.finance.transaction.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StatisticsServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @InjectMocks
    private StatisticsService statisticsService;

    @Test
    void getMonthlyStatistics_withActivity_returnsCalculatedTotals() {
        var categoryTotal = mock(CategoryTotalProjection.class);
        var budget = mock(Budget.class);
        when(bankAccountRepository.existsByIdAndUser_Email(1L, "test@email.com")).thenReturn(true);
        when(transactionRepository.sumAmountByBankAccountAndTypeBetween(
                eq(1L), eq(TransactionType.INCOME), any(), any())).thenReturn(new BigDecimal("2000.00"));
        when(transactionRepository.sumAmountByBankAccountAndTypeBetween(
                eq(1L), eq(TransactionType.EXPENSE), any(), any())).thenReturn(new BigDecimal("120.00"));
        when(categoryTotal.getCategory()).thenReturn(TransactionCategory.FOOD);
        when(categoryTotal.getTotal()).thenReturn(new BigDecimal("120.00"));
        when(transactionRepository.sumExpensesByCategoryBetween(eq(1L), any(), any()))
                .thenReturn(List.of(categoryTotal));
        when(budget.getCategory()).thenReturn(TransactionCategory.FOOD);
        when(budget.getAmount()).thenReturn(new BigDecimal("300.00"));
        when(budgetRepository.findAllByBankAccount_IdAndMonthOrderByCategory(
                1L, YearMonth.of(2026, 8).atDay(1))).thenReturn(List.of(budget));

        var statistics = statisticsService.getMonthlyStatistics(
                1L, YearMonth.of(2026, 8), ZoneOffset.UTC, "test@email.com");

        assertEquals(new BigDecimal("1880.00"), statistics.net());
        assertEquals(new BigDecimal("180.00"), statistics.categories().getFirst().remaining());
    }

    @Test
    void getMonthlyStatistics_withMissingBankAccount_throwsNotFoundException() {
        when(bankAccountRepository.existsByIdAndUser_Email(1L, "test@email.com")).thenReturn(false);

        assertThrows(NotFoundException.class, () -> statisticsService.getMonthlyStatistics(
                1L, YearMonth.of(2026, 8), ZoneOffset.UTC, "test@email.com"));

        verifyNoInteractions(transactionRepository, budgetRepository);
    }
}
