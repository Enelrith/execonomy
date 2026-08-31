package com.enelrith.execonomy.finance.account.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateBankAccountRequest(
        @Size(message = "{bankAccount.name.size}", max = 255)
        @NotBlank(message = "{bankAccount.name.notBlank}")
        String name) {
    public UpdateBankAccountRequest {
        name = name == null ? null : name.strip();
    }
}
