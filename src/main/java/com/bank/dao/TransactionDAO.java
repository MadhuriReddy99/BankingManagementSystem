package com.bank.dao;

import com.bank.model.Transaction;
import com.bank.model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public void addTransaction(Connection con, Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(account_number, txn_type, amount, balance_after, related_account, description) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, t.getAccountNumber());
            ps.setString(2, t.getTxnType().name());
            ps.setBigDecimal(3, t.getAmount());
            ps.setBigDecimal(4, t.getBalanceAfter());

            if (t.getRelatedAccount() == null) {
                ps.setNull(5, Types.BIGINT);
            } else {
                ps.setLong(5, t.getRelatedAccount());
            }

            ps.setString(6, t.getDescription());
            ps.executeUpdate();
        }
    }

    public List<Transaction> getTransactionsByAccount(Connection con, long accountNumber)
            throws SQLException {
        String sql = "SELECT txn_id, account_number, txn_type, amount, balance_after, "
                + "related_account, description, txn_time "
                + "FROM transactions WHERE account_number = ? "
                + "ORDER BY txn_time DESC, txn_id DESC";
        List<Transaction> list = new ArrayList<>();

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long related = rs.getLong("related_account");
                    Long relatedAccount = rs.wasNull() ? null : related;

                    list.add(new Transaction(
                            rs.getLong("txn_id"),
                            rs.getLong("account_number"),
                            TransactionType.valueOf(rs.getString("txn_type")),
                            rs.getBigDecimal("amount"),
                            rs.getBigDecimal("balance_after"),
                            relatedAccount,
                            rs.getString("description"),
                            rs.getTimestamp("txn_time")));
                }
            }
        }
        return list;
    }
}