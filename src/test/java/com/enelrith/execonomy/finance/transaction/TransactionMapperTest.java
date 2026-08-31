package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.account.CurrencyCode;
import com.enelrith.execonomy.finance.transaction.dto.AddTransactionRequest;
import com.enelrith.execonomy.user.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TransactionMapperTest {

    @Test
    void toEntity_fromAddTransactionRequest_returnsTransaction() {
        var request = new AddTransactionRequest("test", "test",
                new BigDecimal("1000.10"), TransactionType.INCOME, Instant.now()
        );
        var bankAccount = buildTestBankAccount();

        var transaction = TransactionMapper.toEntity(request, bankAccount);

        assertEquals(request.description(), transaction.getDescription());
        assertEquals(request.counterparty(), transaction.getCounterparty());
        assertEquals(request.amount(), transaction.getAmount());
        assertEquals(request.type(), transaction.getType());
        assertEquals(request.occurredAt(), transaction.getOccurredAt());
        assertEquals(bankAccount, transaction.getBankAccount());
    }

    @Test
    void toTransactionDto_fromTransaction_returnsTransactionDto() {
        var bankAccount = buildTestBankAccount();

        var transaction = new Transaction("test", "test", new BigDecimal("1000.10"),
                TransactionType.INCOME, Instant.now(), bankAccount
        );

        var transactionDto = TransactionMapper.toTransactionDto(transaction);

        assertEquals(transaction.getDescription(), transactionDto.description());
        assertEquals(transaction.getCounterparty(), transactionDto.counterparty());
        assertEquals(transaction.getAmount(), transactionDto.amount());
        assertEquals(transaction.getType(), transactionDto.type());
        assertEquals(transaction.getOccurredAt(), transactionDto.occurredAt());
    }

    private BankAccount buildTestBankAccount() {
        var user = new User("test@email.com", "passwordHash", "test", "test");

        return new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.EUR, user);
    }
}
