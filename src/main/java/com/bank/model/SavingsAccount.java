package com.bank.model;

import java.math.BigDecimal;

public class SavingsAccount extends Account {

    private static final BigDecimal MIN_BALANCE = new BigDecimal("500.00");

    public SavingsAccount(long accountNumber, int customerId, BigDecimal balance) {
        super(accountNumber, customerId, balance);
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return MIN_BALANCE;
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}