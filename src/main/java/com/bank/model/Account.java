package com.bank.model;

import com.bank.exception.InsufficientBalanceException;
import java.math.BigDecimal;

public abstract class Account {

    private long accountNumber;
    private int customerId;
    protected BigDecimal balance;

    public Account(long accountNumber, int customerId, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
    }

    public abstract BigDecimal getMinimumBalance();

    public abstract String getAccountType();

    public void deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) throws InsufficientBalanceException {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        BigDecimal remaining = balance.subtract(amount);
        if (remaining.compareTo(getMinimumBalance()) < 0) {
            throw new InsufficientBalanceException(
                    "Insufficient balance. Minimum balance of " + getMinimumBalance() + " must be maintained.");
        }
        balance = remaining;
    }

    public long getAccountNumber() { return accountNumber; }

    public int getCustomerId() { return customerId; }

    public BigDecimal getBalance() { return balance; }

    @Override
    public String toString() {
        return getAccountType() + " Account [" + accountNumber + "] Balance: " + balance;
    }
}