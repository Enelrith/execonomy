package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.finance.account.dto.CreateBankAccountRequest;
import com.enelrith.execonomy.user.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BankAccountMapperTest {

    @Test
    void toEntity_fromCreateBankAccountRequest_returnsBankAccount() {
        var request = new CreateBankAccountRequest("test", new BigDecimal("1000.10"), CurrencyCode.USD);
        var user = buildTestUser();

        var bankAccount = BankAccountMapper.toEntity(request, user);

        assertEquals(request.name(), bankAccount.getName());
        assertEquals(request.balance(), bankAccount.getBalance());
        assertEquals(request.currency(), bankAccount.getCurrency());
        assertEquals(user, bankAccount.getUser());
    }

    @Test
    void toBankAccountDto_fromBankAccount_returnsBankAccountDto() {
        var user = buildTestUser();
        var bankAccount = new BankAccount("test", new BigDecimal("1000.10"), CurrencyCode.USD, user);

        var bankAccountDto = BankAccountMapper.toBankAccountDto(bankAccount);

        assertEquals(bankAccount.getName(), bankAccountDto.name());
        assertEquals(bankAccount.getBalance(), bankAccountDto.balance());
        assertEquals(bankAccount.getCurrency(), bankAccountDto.currency());
    }

    private User buildTestUser() {
        return new User("test@email.com", "passwordHash", "test", "test");
    }
}
