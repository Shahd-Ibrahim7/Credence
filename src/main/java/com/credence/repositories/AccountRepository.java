package com.credence.repositories;

import com.credence.datastructures.AccountLinkedList;
import com.credence.models.Account;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AccountRepository {

    public void saveAll(Connection conn, AccountLinkedList accounts) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM accounts");   // مش TRUNCATE لأنه بيعمل commit تلقائي
        }
        String sql = "INSERT INTO accounts (account_no, holder_name, balance) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            Account[] all = accounts.toArray();
            for (Account a : all) {
                ps.setInt(1, a.getAccountNo());
                ps.setString(2, a.getHolderName());
                ps.setLong(3, a.getBalance());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    public void loadInto(Connection conn, AccountLinkedList accounts) throws SQLException {
        String sql = "SELECT account_no, holder_name, balance FROM accounts ORDER BY account_no";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Account a = new Account(rs.getInt("account_no"), rs.getString("holder_name"));
                a.setBalance(rs.getLong("balance"));
                accounts.add(a);
            }
        }
    }
}