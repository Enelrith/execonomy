package com.enelrith.execonomy.finance.statistics;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.budget.BudgetRepository;
import com.enelrith.execonomy.finance.statistics.dto.CategorySpendingDto;
import com.enelrith.execonomy.finance.statistics.dto.MonthlyStatisticsDto;
import com.enelrith.execonomy.finance.transaction.CategoryTotalProjection;
import com.enelrith.execonomy.finance.transaction.TransactionRepository;
import com.enelrith.execonomy.finance.transaction.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;

@Service
@Transactional(readOnly = true)
public class StatisticsService {
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final BankAccountRepository bankAccountRepository;

    public StatisticsService(TransactionRepository transactionRepository,
                             BudgetRepository budgetRepository,
                             BankAccountRepository bankAccountRepository) {
        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.bankAccountRepository = bankAccountRepository;
    }

    public MonthlyStatisticsDto getMonthlyStatistics(Long bankAccountId, YearMonth month,
                                                     ZoneId timezone, String userEmail) {
        if (!bankAccountRepository.existsByIdAndUser_Email(bankAccountId, userEmail))
            throw new NotFoundException("Bank account not found");

        var start = month.atDay(1).atStartOfDay(timezone).toInstant();
        var end = month.plusMonths(1).atDay(1).atStartOfDay(timezone).toInstant();
        var income = transactionRepository.sumAmountByBankAccountAndTypeBetween(
                bankAccountId, TransactionType.INCOME, start, end);
        var expenses = transactionRepository.sumAmountByBankAccountAndTypeBetween(
                bankAccountId, TransactionType.EXPENSE, start, end);

        var categories = new LinkedHashMap<com.enelrith.execonomy.finance.transaction.TransactionCategory,
                CategorySpendingDto>();
        for (CategoryTotalProjection total : transactionRepository.sumExpensesByCategoryBetween(
                bankAccountId, start, end)) {
            categories.put(total.getCategory(), new CategorySpendingDto(
                    total.getCategory(), total.getTotal(), null, null));
        }
        for (var budget : budgetRepository.findAllByBankAccount_IdAndMonthOrderByCategory(
                bankAccountId, month.atDay(1))) {
            var current = categories.get(budget.getCategory());
            var spent = current != null ? current.spent() : BigDecimal.ZERO;
            categories.put(budget.getCategory(), new CategorySpendingDto(
                    budget.getCategory(), spent, budget.getAmount(), budget.getAmount().subtract(spent)));
        }

        var categoryList = new ArrayList<>(categories.values());
        categoryList.sort(Comparator.comparing(CategorySpendingDto::spent).reversed());

        return new MonthlyStatisticsDto(month, income, expenses, income.subtract(expenses), categoryList);
    }
}
