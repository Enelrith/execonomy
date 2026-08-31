package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BudgetRepository extends JpaRepository<Budget, Long> {
    List<Budget> findAllByBankAccount_IdAndMonthOrderByCategory(Long bankAccountId, LocalDate month);

    Optional<Budget> findByBankAccount_IdAndMonthAndCategory(
            Long bankAccountId, LocalDate month, TransactionCategory category);
}
