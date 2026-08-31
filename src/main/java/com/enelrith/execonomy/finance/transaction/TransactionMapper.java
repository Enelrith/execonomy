package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.transaction.dto.AddTransactionRequest;
import com.enelrith.execonomy.finance.transaction.dto.TransactionDto;

public class TransactionMapper {

    private TransactionMapper() {}

    public static Transaction toEntity(AddTransactionRequest request, BankAccount bankAccount) {
        if (request == null || bankAccount == null) return null;

        return new Transaction(request.description(), request.counterparty(),
                request.amount(), request.type(), request.category(), request.occurredAt(), bankAccount
        );
    }

    public static TransactionDto toTransactionDto(Transaction transaction) {
        if (transaction == null) return null;

        return new TransactionDto(transaction.getId(), transaction.getDescription(), transaction.getCounterparty(),
                transaction.getAmount(), transaction.getType(), transaction.getCategory(), transaction.getOccurredAt()
        );
    }
}
