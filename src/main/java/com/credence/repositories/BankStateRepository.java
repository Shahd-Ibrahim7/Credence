package com.credence.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class BankStateRepository {

    public record Counters(int nextAccountNo, int nextTransactionNo) {}

    public void save(Connection conn, int nextAccountNo, int nextTransactionNo) throws SQLException {
        String sql = "REPLACE INTO bank_state (id, next_account_no, next_transaction_no) VALUES (1, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nextAccountNo);
            ps.setInt(2, nextTransactionNo);
            ps.executeUpdate();
        }
    }

    // مرجّع null لو أول تشغيل (مفيش حاجة محفوظة)
    public Counters load(Connection conn) throws SQLException {
        String sql = "SELECT next_account_no, next_transaction_no FROM bank_state WHERE id = 1";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                return new Counters(rs.getInt("next_account_no"), rs.getInt("next_transaction_no"));
            }
            return null;
        }
    }
}