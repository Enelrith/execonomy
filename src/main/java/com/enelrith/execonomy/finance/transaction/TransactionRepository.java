package com.enelrith.execonomy.finance.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Page<Transaction> findAllByBankAccount_Id(Long bankAccountId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from Transaction t " +
            "join fetch t.bankAccount bankAccount " +
            "where t.id = :id and bankAccount.user.email = :userEmail")
    Optional<Transaction> findByIdAndUserEmailForUpdate(@Param("id") Long id,
                                                        @Param("userEmail") String userEmail);
}
