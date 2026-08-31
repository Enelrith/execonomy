package com.enelrith.execonomy.finance.account;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    Optional<BankAccount> findByIdAndUser_Email(Long id, String userEmail);

    List<BankAccount> findAllByUser_EmailOrderByUpdatedAtDesc(String userEmail);

    boolean existsByNameIgnoreCaseAndUser_Email(String name, String userEmail);
    boolean existsByIdAndUser_Email(Long id, String userEmail);
}