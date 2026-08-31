package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.account.BankAccountRepository;
import com.enelrith.execonomy.finance.account.CurrencyCode;
import com.enelrith.execonomy.finance.transaction.dto.AddTransactionRequest;
import com.enelrith.execonomy.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {
    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BankAccountRepository bankAccountRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void addTransaction_withValidRequestAndTypeIncome_returnsTransactionDto() {
        var request = buildTestAddTransactionRequest();
        var user = buildTestUser();
        var bankAccount = buildTestBankAccount(user);

        when(bankAccountRepository.findByIdAndUserEmailForUpdate(anyLong(), eq(user.getEmail())))
                .thenReturn(Optional.of(bankAccount));
        when(transactionRepository.saveAndFlush(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var transactionDto = transactionService.addTransaction(request, 1L, user.getEmail());

        assertNotNull(transactionDto);
        assertEquals(new BigDecimal("2000.20"), bankAccount.getBalance());

        verify(transactionRepository).saveAndFlush(any(Transaction.class));
    }

    @Test
    void addTransaction_withValidRequestAndTypeExpense_returnsTransactionDto() {
        var request = new AddTransactionRequest("test", "test",
                new BigDecimal("2000.10"), TransactionType.EXPENSE, Instant.now()
        );
        var user = buildTestUser();
        var bankAccount = buildTestBankAccount(user);

        when(bankAccountRepository.findByIdAndUserEmailForUpdate(anyLong(), eq(user.getEmail())))
                .thenReturn(Optional.of(bankAccount));
        when(transactionRepository.saveAndFlush(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var transactionDto = transactionService.addTransaction(request, 1L, user.getEmail());

        assertNotNull(transactionDto);
        assertEquals(new BigDecimal("-1000.00"), bankAccount.getBalance());

        verify(transactionRepository).saveAndFlush(any(Transaction.class));
    }

    @Test
    void addTransaction_withMissingBankAccount_throwsNotFoundException() {
        var request = buildTestAddTransactionRequest();

        when(bankAccountRepository.findByIdAndUserEmailForUpdate(anyLong(), eq("test@email.com")))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> transactionService.addTransaction(request, 1L, "test@email.com")
        );
    }

    @Test
    void getAllTransactions_withExistingBankAccount_returnsTransactionDtoPage() {
        Long bankAccountId = 1L;
        var user = buildTestUser();
        var bankAccount = buildTestBankAccount(user);
        var transaction = new Transaction(
                "test", "test", new BigDecimal("1000.10"),
                TransactionType.INCOME, Instant.now(), bankAccount
        );
        var pageable = PageRequest.of(
                0, 20,
                Sort.by(Sort.Order.desc("occurredAt"), Sort.Order.desc("id"))
        );

        when(bankAccountRepository.existsByIdAndUser_Email(bankAccountId, user.getEmail())).thenReturn(true);
        when(transactionRepository.findAllByBankAccount_Id(bankAccountId, pageable))
                .thenReturn(new PageImpl<>(List.of(transaction), pageable, 1));

        var transactionDtos = transactionService.getAllTransactions(bankAccountId, pageable, user.getEmail());

        assertNotNull(transactionDtos);
        assertEquals(1, transactionDtos.getNumberOfElements());
        assertEquals(transaction.getDescription(), transactionDtos.getContent().getFirst().description());

        verify(transactionRepository).findAllByBankAccount_Id(bankAccountId, pageable);
    }

    @Test
    void getAllTransactions_withMissingBankAccount_throwsNotFoundException() {
        Long bankAccountId = 1L;
        var userEmail = "test@email.com";
        var pageable = PageRequest.of(0, 20);

        when(bankAccountRepository.existsByIdAndUser_Email(bankAccountId, userEmail)).thenReturn(false);

        assertThrows(
                NotFoundException.class,
                () -> transactionService.getAllTransactions(bankAccountId, pageable, userEmail)
        );

        verifyNoInteractions(transactionRepository);
    }

    @Test
    void updateTransaction_withValidRequest_updatesTransactionAndBalance() {
        var user = buildTestUser();
        var bankAccount = new BankAccount("test", new BigDecimal("2000.20"), CurrencyCode.EUR, user);
        var transaction = new Transaction(
                "old", "old", new BigDecimal("1000.10"),
                TransactionType.INCOME, Instant.parse("2026-01-01T10:00:00Z"), bankAccount
        );
        var request = new AddTransactionRequest(
                "updated", "updated", new BigDecimal("200.20"),
                TransactionType.EXPENSE, Instant.parse("2026-02-01T10:00:00Z")
        );

        when(transactionRepository.findByIdAndUserEmailForUpdate(1L, user.getEmail()))
                .thenReturn(Optional.of(transaction));

        var transactionDto = transactionService.updateTransaction(1L, request, user.getEmail());

        assertNotNull(transactionDto);
        assertEquals(request.description(), transaction.getDescription());
        assertEquals(request.type(), transaction.getType());
        assertEquals(new BigDecimal("799.90"), bankAccount.getBalance());
    }

    @Test
    void updateTransaction_withMissingTransaction_throwsNotFoundException() {
        var request = buildTestAddTransactionRequest();
        var userEmail = "test@email.com";

        when(transactionRepository.findByIdAndUserEmailForUpdate(1L, userEmail))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> transactionService.updateTransaction(1L, request, userEmail)
        );
    }

    @Test
    void deleteTransaction_withExistingTransaction_updatesBalanceAndDeletesTransaction() {
        var user = buildTestUser();
        var bankAccount = new BankAccount("test", new BigDecimal("2000.20"), CurrencyCode.EUR, user);
        var transaction = new Transaction(
                "test", "test", new BigDecimal("1000.10"),
                TransactionType.INCOME, Instant.now(), bankAccount
        );

        when(transactionRepository.findByIdAndUserEmailForUpdate(1L, user.getEmail()))
                .thenReturn(Optional.of(transaction));

        transactionService.deleteTransaction(1L, user.getEmail());

        assertEquals(new BigDecimal("1000.10"), bankAccount.getBalance());
        verify(transactionRepository).delete(transaction);
    }

    @Test
    void deleteTransaction_withMissingTransaction_throwsNotFoundException() {
        var userEmail = "test@email.com";

        when(transactionRepository.findByIdAndUserEmailForUpdate(1L, userEmail))
                .thenReturn(Optional.empty());

        assertThrows(
                NotFoundException.class,
                () -> transactionService.deleteTransaction(1L, userEmail)
        );
    }

    private AddTransactionRequest buildTestAddTransactionRequest() {
        return new AddTransactionRequest("test", "test",
                new BigDecimal("1000.10"), TransactionType.INCOME, Instant.now()
        );
    }

    private User buildTestUser() {
        return new User("test@email.com", "passwordHash", "test", "test");
    }

    private BankAccount buildTestBankAccount(User user) {
        return new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.EUR, user);
    }
}
