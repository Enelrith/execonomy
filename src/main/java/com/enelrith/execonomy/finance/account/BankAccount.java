package com.enelrith.execonomy.finance.account;

import com.enelrith.execonomy.common.BaseEntity;
import com.enelrith.execonomy.user.User;
import jakarta.persistence.*;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "bank_accounts")
@SQLRestriction("deleted_at is null")
public class BankAccount extends BaseEntity {

    protected BankAccount() {}

    public BankAccount(String name, BigDecimal balance, CurrencyCode currency, User user) {
        this.name = name.strip();
        this.balance = balance;
        this.currency = currency;
        this.user = user;
    }

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, precision = 17, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private CurrencyCode currency = CurrencyCode.EUR;

    @Column
    private Instant deletedAt = null;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public CurrencyCode getCurrency() {
        return currency;
    }

    public void setCurrency(CurrencyCode currency) {
        this.currency = currency;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}
