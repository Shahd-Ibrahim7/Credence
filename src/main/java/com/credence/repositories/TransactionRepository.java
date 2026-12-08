package com.credence.repositories;

import com.credence.datastructures.TransactionLog;
import com.credence.models.Transaction;
import com.credence.models.TransactionStatus;
import com.credence.models.TransactionType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class TransactionRepository {

    public void saveAll(Connection conn, TransactionLog log) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM transactions");
        }
        String sql = "INSERT INTO transactions (transaction_no, account_no, type, amount, status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < log.count(); i++) {
                Transaction t = log.getAt(i);
                ps.setInt(1, t.getTransactionNo());
                ps.setInt(2, t.getAccountNo());
                ps.setString(3, t.getType().name());
                ps.setLong(4, t.getAmount());
                ps.setString(5, t.getStatus().name());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // ORDER BY transaction_no مهم: الـ Log لازم يفضل مرتب عشان الـ Binary Search
    public void loadInto(Connection conn, TransactionLog log) throws SQLException {
        String sql = "SELECT transaction_no, account_no, type, amount, status "
                   + "FROM transactions ORDER BY transaction_no";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Transaction t = new Transaction(
                        rs.getInt("transaction_no"),
                        rs.getInt("account_no"),
                        TransactionType.valueOf(rs.getString("type")),
                        rs.getLong("amount"));
                t.setStatus(TransactionStatus.valueOf(rs.getString("status")));
                if (!log.add(t)) {
                    throw new IllegalStateException("Saved transactions exceed the log capacity");
                }
            }
        }
    }
}