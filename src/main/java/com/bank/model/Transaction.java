package com.bank.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {

    private long txnId;
    private long accountNumber;
    private TransactionType txnType;
    private BigDecimal amount;
    private BigDecimal balanceAfter;
    private Long relatedAccount;
    private String description;
    private Timestamp txnTime;

    public Transaction(long accountNumber, TransactionType txnType, BigDecimal amount,
                       BigDecimal balanceAfter, Long relatedAccount, String description) {
        this.accountNumber = accountNumber;
        this.txnType = txnType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.relatedAccount = relatedAccount;
        this.description = description;
    }

    public Transaction(long txnId, long accountNumber, TransactionType txnType, BigDecimal amount,
                       BigDecimal balanceAfter, Long relatedAccount, String description,
                       Timestamp txnTime) {
        this(accountNumber, txnType, amount, balanceAfter, relatedAccount, description);
        this.txnId = txnId;
        this.txnTime = txnTime;
    }

    public long getTxnId() { return txnId; }

    public long getAccountNumber() { return accountNumber; }

    public TransactionType getTxnType() { return txnType; }

    public BigDecimal getAmount() { return amount; }

    public BigDecimal getBalanceAfter() { return balanceAfter; }

    public Long getRelatedAccount() { return relatedAccount; }

    public String getDescription() { return description; }

    public Timestamp getTxnTime() { return txnTime; }

    @Override
    public String toString() {
        return txnTime + " | " + txnType + " | " + amount + " | Balance: " + balanceAfter
                + (relatedAccount != null ? " | Related A/C: " + relatedAccount : "")
                + (description != null ? " | " + description : "");
    }
}