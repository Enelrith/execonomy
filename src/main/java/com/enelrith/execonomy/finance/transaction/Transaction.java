package com.enelrith.execonomy.finance.transaction;

import com.enelrith.execonomy.common.BaseEntity;
import com.enelrith.execonomy.finance.account.BankAccount;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class Transaction extends BaseEntity {

    protected Transaction() {}

    public Transaction(String description, String counterparty, BigDecimal amount,
                       TransactionType type, Instant occurredAt, BankAccount bankAccount) {
        this(description, counterparty, amount, type, TransactionCategory.OTHER, occurredAt, bankAccount);
    }

    public Transaction(String description, String counterparty, BigDecimal amount,
                       TransactionType type, TransactionCategory category,
                       Instant occurredAt, BankAccount bankAccount) {
        this.description = description;
        this.counterparty = counterparty;
        this.amount = amount;
        this.type = type;
        this.category = category;
        this.occurredAt = occurredAt;
        this.bankAccount = bankAccount;
    }

    @Column(nullable = false, length = 1000)
    private String description;

    @Column
    private String counterparty;

    @Column(nullable = false, precision = 17, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionCategory category;

    @Column(nullable = false)
    private Instant occurredAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private BankAccount bankAccount;

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCounterparty() {
        return counterparty;
    }

    public void setCounterparty(String counterparty) {
        this.counterparty = counterparty;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public void setCategory(TransactionCategory category) {
        this.category = category;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(Instant occurredAt) {
        this.occurredAt = occurredAt;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }

    public void setBankAccount(BankAccount bankAccount) {
        this.bankAccount = bankAccount;
    }
}
