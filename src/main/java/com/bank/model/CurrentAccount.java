package com.bank.model;

import java.math.BigDecimal;

public class CurrentAccount extends Account {

    private static final BigDecimal MIN_BALANCE = BigDecimal.ZERO;

    public CurrentAccount(long accountNumber, int customerId, BigDecimal balance) {
        super(accountNumber, customerId, balance);
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return MIN_BALANCE;
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }
}