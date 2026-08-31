package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.account.CurrencyCode;
import com.enelrith.execonomy.finance.budget.dto.SetBudgetRequest;
import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import com.enelrith.execonomy.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {
    @Mock
    private BudgetRepository budgetRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @InjectMocks
    private BudgetService budgetService;

    @Test
    void getBudgets_withExistingBankAccount_returnsBudgetsForMonth() {
        var user = buildTestUser();
        var bankAccount = buildTestBankAccount(user);
        var month = LocalDate.of(2026, 8, 1);
        var budget = new Budget(month, TransactionCategory.FOOD, new BigDecimal("300.00"), bankAccount);

        when(bankAccountRepository.existsByIdAndUser_Email(1L, user.getEmail())).thenReturn(true);
        when(budgetRepository.findAllByBankAccount_IdAndMonthOrderByCategory(1L, month))
                .thenReturn(List.of(budget));

        var budgets = budgetService.getBudgets(1L, month, user.getEmail());

        assertEquals(1, budgets.size());
        assertEquals(TransactionCategory.FOOD, budgets.getFirst().category());
        assertEquals(new BigDecimal("300.00"), budgets.getFirst().amount());
    }

    @Test
    void setBudget_withNewCategory_createsBudget() {
        var user = buildTestUser();
        var bankAccount = buildTestBankAccount(user);
        var request = buildTestSetBudgetRequest();

        when(bankAccountRepository.findByIdAndUser_Email(1L, user.getEmail()))
                .thenReturn(Optional.of(bankAccount));
        when(budgetRepository.findByBankAccount_IdAndMonthAndCategory(
                1L, request.month(), request.category())).thenReturn(Optional.empty());
        when(budgetRepository.saveAndFlush(any(Budget.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var budgetDto = budgetService.setBudget(1L, request, user.getEmail());

        assertNotNull(budgetDto);
        assertEquals(request.amount(), budgetDto.amount());
        verify(budgetRepository).saveAndFlush(any(Budget.class));
    }

    @Test
    void setBudget_withExistingCategory_updatesAmount() {
        var user = buildTestUser();
        var bankAccount = buildTestBankAccount(user);
        var request = buildTestSetBudgetRequest();
        var budget = new Budget(
                request.month(), request.category(), new BigDecimal("100.00"), bankAccount);

        when(bankAccountRepository.findByIdAndUser_Email(1L, user.getEmail()))
                .thenReturn(Optional.of(bankAccount));
        when(budgetRepository.findByBankAccount_IdAndMonthAndCategory(
                1L, request.month(), request.category())).thenReturn(Optional.of(budget));
        when(budgetRepository.saveAndFlush(budget)).thenReturn(budget);

        var budgetDto = budgetService.setBudget(1L, request, user.getEmail());

        assertEquals(request.amount(), budget.getAmount());
        assertEquals(request.amount(), budgetDto.amount());
    }

    @Test
    void deleteBudget_withMissingBankAccount_throwsNotFoundException() {
        when(bankAccountRepository.existsByIdAndUser_Email(1L, "test@email.com"))
                .thenReturn(false);

        assertThrows(NotFoundException.class, () -> budgetService.deleteBudget(
                1L, LocalDate.of(2026, 8, 1), TransactionCategory.FOOD, "test@email.com"));

        verifyNoInteractions(budgetRepository);
    }

    private SetBudgetRequest buildTestSetBudgetRequest() {
        return new SetBudgetRequest(
                LocalDate.of(2026, 8, 1), TransactionCategory.FOOD, new BigDecimal("300.00"));
    }

    private User buildTestUser() {
        return new User("test@email.com", "passwordHash", "test", "test");
    }

    private BankAccount buildTestBankAccount(User user) {
        return new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.EUR, user);
    }
}
