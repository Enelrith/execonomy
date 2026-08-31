package com.enelrith.execonomy.finance.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findAllByBankAccount_Id(Long bankAccountId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Transaction t " +
            "join fetch t.bankAccount bankAccount " +
            "where t.id = :id and bankAccount.user.email = :userEmail")
    Optional<Transaction> findByIdAndUserEmailForUpdate(@Param("id") Long id,
                                                         @Param("userEmail") String userEmail);

    @Query("select coalesce(sum(transaction.amount), 0) from Transaction transaction " +
            "where transaction.bankAccount.id = :bankAccountId and transaction.type = :type " +
            "and transaction.occurredAt >= :start and transaction.occurredAt < :end")
    BigDecimal sumAmountByBankAccountAndTypeBetween(@Param("bankAccountId") Long bankAccountId,
                                                    @Param("type") TransactionType type,
                                                    @Param("start") Instant start,
                                                    @Param("end") Instant end);

    @Query("select transaction.category as category, sum(transaction.amount) as total " +
            "from Transaction transaction where transaction.bankAccount.id = :bankAccountId " +
            "and transaction.type = com.enelrith.execonomy.finance.transaction.TransactionType.EXPENSE " +
            "and transaction.occurredAt >= :start and transaction.occurredAt < :end " +
            "group by transaction.category order by sum(transaction.amount) desc")
    List<CategoryTotalProjection> sumExpensesByCategoryBetween(
            @Param("bankAccountId") Long bankAccountId,
            @Param("start") Instant start,
            @Param("end") Instant end);
}
