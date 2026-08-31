package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.budget.dto.BudgetDto;
import com.enelrith.execonomy.finance.budget.dto.SetBudgetRequest;
import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final BankAccountRepository bankAccountRepository;

    public static final Logger log = LoggerFactory.getLogger(BudgetService.class);

    public BudgetService(BudgetRepository budgetRepository, BankAccountRepository bankAccountRepository) {
        this.budgetRepository = budgetRepository;
        this.bankAccountRepository = bankAccountRepository;
    }

    public List<BudgetDto> getBudgets(Long bankAccountId, LocalDate month, String userEmail) {
        if (!bankAccountRepository.existsByIdAndUser_Email(bankAccountId, userEmail))
            throw new NotFoundException("Bank account not found");

        return budgetRepository
                .findAllByBankAccount_IdAndMonthOrderByCategory(bankAccountId, month.withDayOfMonth(1))
                .stream()
                .map(BudgetMapper::toBudgetDto)
                .toList();
    }

    @Transactional
    public BudgetDto setBudget(Long bankAccountId, SetBudgetRequest request, String userEmail) {
        var bankAccount = bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail)
                .orElseThrow(() -> new NotFoundException("Bank account not found"));
        var budget = budgetRepository
                .findByBankAccount_IdAndMonthAndCategory(bankAccountId, request.month(), request.category())
                .orElseGet(() -> new Budget(request.month(), request.category(), request.amount(), bankAccount));

        budget.setAmount(request.amount());
        var savedBudget = budgetRepository.saveAndFlush(budget);

        log.info("Set {} budget for bank account with id: {}", request.category(), bankAccountId);

        return BudgetMapper.toBudgetDto(savedBudget);
    }

    @Transactional
    public void deleteBudget(Long bankAccountId, LocalDate month, TransactionCategory category, String userEmail) {
        if (!bankAccountRepository.existsByIdAndUser_Email(bankAccountId, userEmail))
            throw new NotFoundException("Bank account not found");
        var budget = budgetRepository
                .findByBankAccount_IdAndMonthAndCategory(bankAccountId, month.withDayOfMonth(1), category)
                .orElseThrow(() -> new NotFoundException("Budget not found"));

        budgetRepository.delete(budget);
        log.info("Deleted {} budget for bank account with id: {}", category, bankAccountId);
    }
}
