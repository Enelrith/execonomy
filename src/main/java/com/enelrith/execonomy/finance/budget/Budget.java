package com.enelrith.execonomy.finance.budget;

import com.enelrith.execonomy.common.BaseEntity;
import com.enelrith.execonomy.finance.account.BankAccount;
import com.enelrith.execonomy.finance.transaction.TransactionCategory;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "budgets")
public class Budget extends BaseEntity {

    protected Budget() {}

    public Budget(LocalDate month, TransactionCategory category, BigDecimal amount, BankAccount bankAccount) {
        this.month = month.withDayOfMonth(1);
        this.category = category;
        this.amount = amount;
        this.bankAccount = bankAccount;
    }

    @Column(nullable = false)
    private LocalDate month;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionCategory category;

    @Column(nullable = false, precision = 17, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bank_account_id", nullable = false)
    private BankAccount bankAccount;

    public LocalDate getMonth() {
        return month;
    }

    public TransactionCategory getCategory() {
        return category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BankAccount getBankAccount() {
        return bankAccount;
    }
}
