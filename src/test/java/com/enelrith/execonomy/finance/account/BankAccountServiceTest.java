package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.common.exception.AlreadyExistsException;
import com.enelrith.execonomy.common.exception.NotFoundException;
import com.enelrith.execonomy.finance.account.dto.CreateBankAccountRequest;
import com.enelrith.execonomy.finance.account.dto.UpdateBankAccountRequest;
import com.enelrith.execonomy.user.User;
import com.enelrith.execonomy.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BankAccountServiceTest {

    @Mock
    private BankAccountRepository bankAccountRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private BankAccountService bankAccountService;

    @Test
    void createBankAccount_withValidRequestAndExistingUser_returnsBankAccountDto() {
        var user = buildTestUser();
        var request = buildTestCreateBankAccountRequest();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bankAccountRepository.existsByNameIgnoreCaseAndUser_Email(request.name(), user.getEmail())).thenReturn(false);
        when(bankAccountRepository.saveAndFlush(any(BankAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var bankAccountDto = bankAccountService.createBankAccount(request, user.getEmail());

        assertNotNull(bankAccountDto);

        verify(userRepository, times(1)).findByEmail(user.getEmail());
        verify(bankAccountRepository, times(1)).existsByNameIgnoreCaseAndUser_Email(request.name(), user.getEmail());
        verify(bankAccountRepository, times(1)).saveAndFlush(any(BankAccount.class));
    }

    @Test
    void createBankAccount_withValidRequestAndMissingUser_throwsNotFoundException() {
        var user = buildTestUser();
        var request = buildTestCreateBankAccountRequest();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());

        var userEmail = user.getEmail();
        assertThrows(NotFoundException.class,
                () -> bankAccountService.createBankAccount(request, userEmail)
        );
    }

    @Test
    void createBankAccount_withExistingNameAndExistingUser_throwsAlreadyExistsException() {
        var user = buildTestUser();
        var request = buildTestCreateBankAccountRequest();

        when(userRepository.findByEmail(anyString())).thenReturn(Optional.of(user));
        when(bankAccountRepository.existsByNameIgnoreCaseAndUser_Email(request.name(), user.getEmail())).thenReturn(true);

        var userEmail = user.getEmail();
        assertThrows(AlreadyExistsException.class,
                () -> bankAccountService.createBankAccount(request, userEmail)
        );
    }

    @Test
    void createBankAccount_whenNameIsInsertedConcurrently_throwsAlreadyExistsException() {
        var user = buildTestUser();
        var request = buildTestCreateBankAccountRequest();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(bankAccountRepository.existsByNameIgnoreCaseAndUser_Email(request.name(), user.getEmail()))
                .thenReturn(false);
        when(bankAccountRepository.saveAndFlush(any(BankAccount.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate account name"));

        assertThrows(
                AlreadyExistsException.class,
                () -> bankAccountService.createBankAccount(request, user.getEmail())
        );
    }

    @Test
    void getBankAccount_withExistingBankAccountAndExistingUser_returnsBankAccountDto() {
        Long bankAccountId = 1L;
        var userEmail = "test@email.com";
        var user = buildTestUser();
        var bankAccount = new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.USD, user);

        when(bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail)).thenReturn(Optional.of(bankAccount));

        var bankAccountDto = bankAccountService.getBankAccount(bankAccountId, userEmail);

        assertNotNull(bankAccountDto);

        verify(bankAccountRepository, times(1)).findByIdAndUser_Email(bankAccountId, userEmail);
    }

    @Test
    void getBankAccount_withMissingBankAccount_throwsNotFoundException() {
        Long bankAccountId = 1L;
        var userEmail = "test@email.com";

        when(bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> bankAccountService.getBankAccount(bankAccountId, userEmail));
    }

    @Test
    void updateBankAccount_withValidRequest_returnsBankAccountDto() {
        Long bankAccountId = 1L;
        var userEmail = "test@email.com";
        var request = new UpdateBankAccountRequest("updated");
        var bankAccount = new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.EUR, buildTestUser());

        when(bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail))
                .thenReturn(Optional.of(bankAccount));
        when(bankAccountRepository.existsByNameIgnoreCaseAndUser_EmailAndIdNot(
                request.name(), userEmail, bankAccountId)).thenReturn(false);

        var bankAccountDto = bankAccountService.updateBankAccount(bankAccountId, request, userEmail);

        assertNotNull(bankAccountDto);
        assertEquals(request.name(), bankAccount.getName());
    }

    @Test
    void updateBankAccount_withExistingName_throwsAlreadyExistsException() {
        Long bankAccountId = 1L;
        var userEmail = "test@email.com";
        var request = new UpdateBankAccountRequest("existing");
        var bankAccount = new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.EUR, buildTestUser());

        when(bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail))
                .thenReturn(Optional.of(bankAccount));
        when(bankAccountRepository.existsByNameIgnoreCaseAndUser_EmailAndIdNot(
                request.name(), userEmail, bankAccountId)).thenReturn(true);

        assertThrows(
                AlreadyExistsException.class,
                () -> bankAccountService.updateBankAccount(bankAccountId, request, userEmail)
        );
    }

    @Test
    void archiveBankAccount_withExistingBankAccount_setsDeletedAt() {
        Long bankAccountId = 1L;
        var userEmail = "test@email.com";
        var bankAccount = new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.EUR, buildTestUser());

        when(bankAccountRepository.findByIdAndUser_Email(bankAccountId, userEmail))
                .thenReturn(Optional.of(bankAccount));

        bankAccountService.archiveBankAccount(bankAccountId, userEmail);

        assertNotNull(bankAccount.getDeletedAt());
    }

    private User buildTestUser() {
        return new User("test@email.com", "passwordHash", "test", "test");
    }

    private CreateBankAccountRequest buildTestCreateBankAccountRequest() {
        return new CreateBankAccountRequest("test", new BigDecimal("1000.10"), CurrencyCode.USD);
    }
}
