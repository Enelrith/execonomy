package com.enelrith.execonomy.finance.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByIdAndUser_Email(Long id, String userEmail);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select bankAccount from BankAccount bankAccount " +
            "where bankAccount.id = :id and bankAccount.user.email = :userEmail")
    Optional<BankAccount> findByIdAndUserEmailForUpdate(@Param("id") Long id,
                                                        @Param("userEmail") String userEmail);

    List<BankAccount> findAllByUser_EmailOrderByUpdatedAtDesc(String userEmail);

    boolean existsByNameIgnoreCaseAndUser_Email(String name, String userEmail);
    boolean existsByNameIgnoreCaseAndUser_EmailAndIdNot(String name, String userEmail, Long id);

    boolean existsByIdAndUser_Email(Long id, String userEmail);
}
