package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.TransactionDAO;
import com.bank.db.DBConnection;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InsufficientBalanceException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Business logic layer. Decides what is allowed and makes sure
 * multi-step operations either fully succeed or fully roll back.
 */
public class BankService {

    private static final BigDecimal SAVINGS_MIN_OPENING = new BigDecimal("500");

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    // ---------- Customers ----------

    public int registerCustomer(Customer customer) throws SQLException {
        if (!customer.getPhone().matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must be exactly 10 digits.");
        }
        try (Connection con = DBConnection.getConnection()) {
            if (customerDAO.emailExists(con, customer.getEmail())) {
                throw new IllegalArgumentException("A customer with this email already exists.");
            }
            return customerDAO.addCustomer(con, customer);
        }
    }

    // ---------- Accounts ----------

    public long openAccount(int customerId, String accountType, BigDecimal initialDeposit)
            throws SQLException {
        String type = accountType.toUpperCase();
        if (!type.equals("SAVINGS") && !type.equals("CURRENT")) {
            throw new IllegalArgumentException("Account type must be SAVINGS or CURRENT.");
        }
        if (initialDeposit.signum() < 0) {
            throw new IllegalArgumentException("Initial deposit cannot be negative.");
        }
        if (type.equals("SAVINGS") && initialDeposit.compareTo(SAVINGS_MIN_OPENING) < 0) {
            throw new IllegalArgumentException(
                    "A savings account needs an opening deposit of at least " + SAVINGS_MIN_OPENING + ".");
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);   // start a transaction
            try {
                if (customerDAO.getCustomerById(con, customerId) == null) {
                    throw new IllegalArgumentException("Customer not found: " + customerId);
                }
                long accountNumber = accountDAO.createAccount(con, customerId, type, initialDeposit);

                if (initialDeposit.signum() > 0) {
                    transactionDAO.addTransaction(con, new Transaction(accountNumber,
                            TransactionType.DEPOSIT, initialDeposit, initialDeposit,
                            null, "Opening balance"));
                }
                con.commit();
                return accountNumber;
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    public BigDecimal getBalance(long accountNumber) throws SQLException, AccountNotFoundException {
        try (Connection con = DBConnection.getConnection()) {
            return requireAccount(con, accountNumber).getBalance();
        }
    }

    public List<Transaction> getStatement(long accountNumber)
            throws SQLException, AccountNotFoundException {
        try (Connection con = DBConnection.getConnection()) {
            requireAccount(con, accountNumber);
            return transactionDAO.getTransactionsByAccount(con, accountNumber);
        }
    }

    // ---------- Money operations ----------

    public void deposit(long accountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = requireAccountForUpdate(con, accountNumber);
                account.deposit(amount);

                accountDAO.updateBalance(con, accountNumber, account.getBalance());
                transactionDAO.addTransaction(con, new Transaction(accountNumber,
                        TransactionType.DEPOSIT, amount, account.getBalance(), null, "Cash deposit"));
                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    public void withdraw(long accountNumber, BigDecimal amount)
            throws SQLException, AccountNotFoundException, InsufficientBalanceException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account = requireAccountForUpdate(con, accountNumber);
                account.withdraw(amount);   // throws if minimum balance would be broken

                accountDAO.updateBalance(con, accountNumber, account.getBalance());
                transactionDAO.addTransaction(con, new Transaction(accountNumber,
                        TransactionType.WITHDRAW, amount, account.getBalance(), null, "Cash withdrawal"));
                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw e;
            }
        }
    }

    /**
     * Moves money between two accounts. All four database changes
     * (two balances, two statement rows) happen in ONE transaction:
     * either all succeed, or none are saved.
     */
    public void transfer(long fromAccount, long toAccount, BigDecimal amount)
            throws SQLException, AccountNotFoundException, InsufficientBalanceException {
        if (fromAccount == toAccount) {
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                // Always lock the lower account number first. If two transfers go in
                // opposite directions at the same time, this prevents a deadlock.
                long first = Math.min(fromAccount, toAccount);
                long second = Math.max(fromAccount, toAccount);
                Account firstAccount = requireAccountForUpdate(con, first);
                Account secondAccount = requireAccountForUpdate(con, second);

                Account source = (fromAccount == first) ? firstAccount : secondAccount;
                Account target = (toAccount == first) ? firstAccount : secondAccount;

                source.withdraw(amount);   // may throw InsufficientBalanceException
                target.deposit(amount);

                accountDAO.updateBalance(con, fromAccount, source.getBalance());
                accountDAO.updateBalance(con, toAccount, target.getBalance());

                transactionDAO.addTransaction(con, new Transaction(fromAccount,
                        TransactionType.TRANSFER_OUT, amount, source.getBalance(),
                        toAccount, "Transfer to " + toAccount));
                transactionDAO.addTransaction(con, new Transaction(toAccount,
                        TransactionType.TRANSFER_IN, amount, target.getBalance(),
                        fromAccount, "Transfer from " + fromAccount));

                con.commit();   // everything is saved together
            } catch (Exception e) {
                con.rollback(); // nothing is saved
                throw e;
            }
        }
    }

    // ---------- Helpers ----------

    private Account requireAccount(Connection con, long accountNumber)
            throws SQLException, AccountNotFoundException {
        Account account = accountDAO.getAccount(con, accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return account;
    }

    private Account requireAccountForUpdate(Connection con, long accountNumber)
            throws SQLException, AccountNotFoundException {
        Account account = accountDAO.getAccountForUpdate(con, accountNumber);
        if (account == null) {
            throw new AccountNotFoundException("Account not found: " + accountNumber);
        }
        return account;
    }
}