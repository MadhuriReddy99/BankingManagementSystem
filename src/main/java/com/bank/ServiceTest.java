package com.bank;

import com.bank.exception.InsufficientBalanceException;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;

import java.math.BigDecimal;

/**
 * Temporary test for Stage 3. Delete after Main.java is built in Stage 4.
 */
public class ServiceTest {

    public static void main(String[] args) {
        BankService service = new BankService();

        try {
            int customerId = service.registerCustomer(new Customer("Ravi Kumar",
                    "ravi" + System.currentTimeMillis() + "@example.com",
                    "9876501234", "Warangal"));

            long savings = service.openAccount(customerId, "SAVINGS", new BigDecimal("5000"));
            long current = service.openAccount(customerId, "CURRENT", new BigDecimal("1000"));
            System.out.println("Opened savings " + savings + " and current " + current);

            service.deposit(savings, new BigDecimal("2000"));
            service.withdraw(savings, new BigDecimal("500"));
            service.transfer(savings, current, new BigDecimal("1500"));
            System.out.println("After deposit, withdraw and transfer:");
            System.out.println("  Savings: " + service.getBalance(savings));   // expect 5000.00
            System.out.println("  Current: " + service.getBalance(current));   // expect 2500.00

            // This must FAIL: 5000 - 4800 = 200, below the 500 minimum
            try {
                service.withdraw(savings, new BigDecimal("4800"));
            } catch (InsufficientBalanceException e) {
                System.out.println("Withdraw blocked: " + e.getMessage());
            }

            // This must FAIL and roll back: nothing should change
            try {
                service.transfer(savings, current, new BigDecimal("9999"));
            } catch (InsufficientBalanceException e) {
                System.out.println("Transfer blocked: " + e.getMessage());
            }
            System.out.println("Balances after failed attempts (should be unchanged):");
            System.out.println("  Savings: " + service.getBalance(savings));
            System.out.println("  Current: " + service.getBalance(current));

            System.out.println("Savings statement:");
            for (Transaction t : service.getStatement(savings)) {
                System.out.println("  " + t);
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}