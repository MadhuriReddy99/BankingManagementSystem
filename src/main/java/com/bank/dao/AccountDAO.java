package com.bank.dao;

import com.bank.model.Account;
import com.bank.model.CurrentAccount;
import com.bank.model.SavingsAccount;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    public long createAccount(Connection con, int customerId, String accountType,
                              BigDecimal initialBalance) throws SQLException {
        String sql = "INSERT INTO accounts (customer_id, account_type, balance) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, customerId);
            ps.setString(2, accountType);
            ps.setBigDecimal(3, initialBalance);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("Account was not created, no account number returned.");
    }

    public Account getAccount(Connection con, long accountNumber) throws SQLException {
        String sql = "SELECT account_number, customer_id, account_type, balance "
                + "FROM accounts WHERE account_number = ? AND status = 'ACTIVE'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Account getAccountForUpdate(Connection con, long accountNumber) throws SQLException {
        String sql = "SELECT account_number, customer_id, account_type, balance "
                + "FROM accounts WHERE account_number = ? AND status = 'ACTIVE' FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Account> getAccountsByCustomer(Connection con, int customerId) throws SQLException {
        String sql = "SELECT account_number, customer_id, account_type, balance "
                + "FROM accounts WHERE customer_id = ? AND status = 'ACTIVE' ORDER BY account_number";
        List<Account> accounts = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        }
        return accounts;
    }

    public boolean updateBalance(Connection con, long accountNumber, BigDecimal newBalance)
            throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountNumber);
            return ps.executeUpdate() == 1;
        }
    }

    public boolean closeAccount(Connection con, long accountNumber) throws SQLException {
        String sql = "UPDATE accounts SET status = 'CLOSED' WHERE account_number = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            return ps.executeUpdate() == 1;
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        long accountNumber = rs.getLong("account_number");
        int customerId = rs.getInt("customer_id");
        String type = rs.getString("account_type");
        BigDecimal balance = rs.getBigDecimal("balance");

        if ("SAVINGS".equals(type)) {
            return new SavingsAccount(accountNumber, customerId, balance);
        }
        return new CurrentAccount(accountNumber, customerId, balance);
    }
}