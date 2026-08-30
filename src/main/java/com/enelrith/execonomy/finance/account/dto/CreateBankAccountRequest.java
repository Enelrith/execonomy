package com.enelrith.execonomy.finance.account.dto;

import com.enelrith.execonomy.finance.account.CurrencyCode;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateBankAccountRequest(
        @Size(message = "{bankAccount.name.size}", max = 255)
        @NotBlank(message = "{bankAccount.name.notBlank}")
        String name,
        @NotNull(message = "{bankAccount.balance.notNull}")
        @Digits(message = "{bankAccount.balance.digits}", integer = 15, fraction = 2)
        BigDecimal balance,
        @NotNull(message = "{bankAccount.currency.notNull}")
        CurrencyCode currency) {
        public CreateBankAccountRequest {
                name = name == null ? null : name.strip();
        }
}