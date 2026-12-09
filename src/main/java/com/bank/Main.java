package com.bank;

import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Console menu. This class only handles input and output.
 * All banking rules live in BankService.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final BankService service = new BankService();

    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("   BANKING MANAGEMENT SYSTEM");
        System.out.println("=====================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            try {
                switch (choice) {
                    case 1 -> registerCustomer();
                    case 2 -> openAccount();
                    case 3 -> deposit();
                    case 4 -> withdraw();
                    case 5 -> transfer();
                    case 6 -> checkBalance();
                    case 7 -> showStatement();
                    case 0 -> {
                        System.out.println("Thank you for banking with us. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Please pick a number from the menu.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (AccountNotFoundException | InsufficientBalanceException e) {
                System.out.println("Failed: " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    // ---------- Menu ----------

    private static void printMenu() {
        System.out.println();
        System.out.println("------------- MAIN MENU -------------");
        System.out.println("1. Register new customer");
        System.out.println("2. Open new account");
        System.out.println("3. Deposit money");
        System.out.println("4. Withdraw money");
        System.out.println("5. Transfer money");
        System.out.println("6. Check balance");
        System.out.println("7. Mini statement");
        System.out.println("0. Exit");
        System.out.println("-------------------------------------");
    }

    // ---------- Actions ----------

    private static void registerCustomer() throws SQLException {
        System.out.println("\n--- Register Customer ---");
        String name = readNonEmpty("Full name: ");
        String email = readEmail("Email: ");
        String phone = readNonEmpty("Phone (10 digits): ");
        String address = readNonEmpty("Address: ");

        int id = service.registerCustomer(new Customer(name, email, phone, address));
        System.out.println("Customer registered successfully. Your Customer ID is: " + id);
    }

    private static void openAccount() throws SQLException {
        System.out.println("\n--- Open Account ---");
        int customerId = readInt("Customer ID: ");

        System.out.println("Account type:  1. Savings (min balance 500)   2. Current (no minimum)");
        int typeChoice = readInt("Choose 1 or 2: ");
        if (typeChoice != 1 && typeChoice != 2) {
            System.out.println("Invalid account type.");
            return;
        }
        String type = (typeChoice == 1) ? "SAVINGS" : "CURRENT";

        BigDecimal initial = readAmount("Opening deposit: ", true);
        long accountNumber = service.openAccount(customerId, type, initial);
        System.out.println("Account opened successfully. Your Account Number is: " + accountNumber);
    }

    private static void deposit() throws SQLException, AccountNotFoundException {
        System.out.println("\n--- Deposit ---");
        long account = readLong("Account number: ");
        BigDecimal amount = readAmount("Amount to deposit: ", false);

        service.deposit(account, amount);
        System.out.println("Deposit successful. New balance: " + service.getBalance(account));
    }

    private static void withdraw()
            throws SQLException, AccountNotFoundException, InsufficientBalanceException {
        System.out.println("\n--- Withdraw ---");
        long account = readLong("Account number: ");
        BigDecimal amount = readAmount("Amount to withdraw: ", false);

        service.withdraw(account, amount);
        System.out.println("Withdrawal successful. New balance: " + service.getBalance(account));
    }

    private static void transfer()
            throws SQLException, AccountNotFoundException, InsufficientBalanceException {
        System.out.println("\n--- Transfer ---");
        long from = readLong("From account number: ");
        long to = readLong("To account number: ");
        BigDecimal amount = readAmount("Amount to transfer: ", false);

        service.transfer(from, to, amount);
        System.out.println("Transfer successful. Your new balance: " + service.getBalance(from));
    }

    private static void checkBalance() throws SQLException, AccountNotFoundException {
        System.out.println("\n--- Check Balance ---");
        long account = readLong("Account number: ");
        System.out.println("Current balance: " + service.getBalance(account));
    }

    private static void showStatement() throws SQLException, AccountNotFoundException {
        System.out.println("\n--- Mini Statement ---");
        long account = readLong("Account number: ");

        List<Transaction> list = service.getStatement(account);
        if (list.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("Latest transactions (newest first):");
        for (Transaction t : list) {
            System.out.println("  " + t);
        }
    }

    // ---------- Input helpers (keep asking until the input is valid) ----------

    private static String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("This field cannot be empty.");
        }
    }

    private static String readEmail(String prompt) {
        while (true) {
            String email = readNonEmpty(prompt);
            if (email.contains("@") && email.contains(".")) {
                return email;
            }
            System.out.println("Please enter a valid email address.");
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static BigDecimal readAmount(String prompt, boolean allowZero) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal amount = new BigDecimal(scanner.nextLine().trim());
                if (amount.signum() < 0 || (!allowZero && amount.signum() == 0)) {
                    System.out.println(allowZero
                            ? "Amount cannot be negative."
                            : "Amount must be greater than zero.");
                } else if (amount.scale() > 2) {
                    System.out.println("Use at most 2 decimal places.");
                } else {
                    return amount.setScale(2, RoundingMode.UNNECESSARY);
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount, for example 1500 or 1500.50");
            }
        }
    }
}