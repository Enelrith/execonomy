package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.finance.account.dto.BankAccountDto;
import com.enelrith.execonomy.finance.account.dto.CreateBankAccountRequest;
import com.enelrith.execonomy.user.User;

public class BankAccountMapper {

    private BankAccountMapper() {}

    public static BankAccount toEntity(CreateBankAccountRequest request, User user) {
        return new BankAccount(request.name(), request.balance(), request.currency(), user);
    }

    public static BankAccountDto toBankAccountDto(BankAccount bankAccount) {
        return new BankAccountDto(bankAccount.getId(), bankAccount.getCreatedAt(), bankAccount.getUpdatedAt(),
                bankAccount.getName(), bankAccount.getBalance(), bankAccount.getCurrency()
        );
    }
}
