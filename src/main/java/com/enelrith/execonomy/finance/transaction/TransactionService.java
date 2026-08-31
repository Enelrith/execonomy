package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.transaction.dto.AddTransactionRequest;
import com.enelrith.execonomy.finance.transaction.dto.TransactionDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final BankAccountRepository bankAccountRepository;

    public static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    public TransactionService(TransactionRepository transactionRepository,
                              BankAccountRepository bankAccountRepository) {
        this.transactionRepository = transactionRepository;
        this.bankAccountRepository = bankAccountRepository;
    }

    @Transactional
    public TransactionDto addTransaction(AddTransactionRequest request, Long bankAccountId, String userEmail) {
        var bankAccount = bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail)
                .orElseThrow(() -> new NotFoundException("Bank account not found"));

        var transaction = TransactionMapper.toEntity(request, bankAccount);
        var savedTransaction = transactionRepository.saveAndFlush(transaction);

        log.info("Added transaction with id: {}", savedTransaction.getId());

        var newBalance = getNewBalance(
                savedTransaction.getAmount(),
                savedTransaction.getType(),
                bankAccount.getBalance()
        );
        bankAccount.setBalance(newBalance);

        log.info("Updated balance for bank account with id: {}", bankAccount.getId());

        return TransactionMapper.toTransactionDto(savedTransaction);
    }

    public Page<TransactionDto> getAllTransactions(Long bankAccountId, Pageable pageable, String userEmail) {
        if (!bankAccountRepository.existsByIdAndUser_Email(bankAccountId, userEmail))
            throw new NotFoundException("Bank account not found");
        var transactions = transactionRepository.findAllByBankAccount_Id(bankAccountId, pageable);

        return transactions.map(TransactionMapper::toTransactionDto);
    }

    private BigDecimal getNewBalance(BigDecimal transactionAmount, TransactionType transactionType, BigDecimal balance) {
        return switch (transactionType) {
            case TransactionType.INCOME -> balance.add(transactionAmount);
            case TransactionType.EXPENSE -> balance.subtract(transactionAmount);
        };
    }
}
