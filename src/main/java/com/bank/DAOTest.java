package com.bank;

import com.bank.dao.AccountDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.TransactionDAO;
import com.bank.db.DBConnection;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.model.TransactionType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class DAOTest {

    public static void main(String[] args) {
        CustomerDAO customerDAO = new CustomerDAO();
        AccountDAO accountDAO = new AccountDAO();
        TransactionDAO transactionDAO = new TransactionDAO();

        try (Connection con = DBConnection.getConnection()) {

            Customer customer = new Customer("Test User",
                    "test" + System.currentTimeMillis() + "@example.com",
                    "9999999999", "Hyderabad");
            int customerId = customerDAO.addCustomer(con, customer);
            System.out.println("Created: " + customerDAO.getCustomerById(con, customerId));

            long accountNumber = accountDAO.createAccount(con, customerId, "SAVINGS",
                    new BigDecimal("1000.00"));
            Account account = accountDAO.getAccount(con, accountNumber);
            System.out.println("Opened: " + account);

            transactionDAO.addTransaction(con, new Transaction(accountNumber,
                    TransactionType.DEPOSIT, new BigDecimal("1000.00"),
                    account.getBalance(), null, "Opening balance"));

            accountDAO.updateBalance(con, accountNumber, new BigDecimal("1500.00"));
            System.out.println("After update: " + accountDAO.getAccount(con, accountNumber));

            System.out.println("Statement:");
            for (Transaction t : transactionDAO.getTransactionsByAccount(con, accountNumber)) {
                System.out.println("  " + t);
            }

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}