package com.credence.repositories;

import com.credence.datastructures.CircularQueue;
import com.credence.models.TellerRequest;
import com.credence.models.TransactionType;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class QueueRepository {

    // position = ترتيب العميل (0 = الأول). الـ DB بتحفظ الترتيب بس، والـ CircularQueue هي اللي بتتحكم فيه
    public void saveAll(Connection conn, CircularQueue queue) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM teller_queue");
        }
        String sql = "INSERT INTO teller_queue (position, account_no, type, amount) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < queue.count(); i++) {
                TellerRequest r = queue.getAt(i);
                ps.setInt(1, i);
                ps.setInt(2, r.getAccountNo());
                ps.setString(3, r.getType().name());
                ps.setLong(4, r.getAmount());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // بنرجّع البناء بـ enqueue() بتاعتنا بنفس الترتيب
    public void loadInto(Connection conn, CircularQueue queue) throws SQLException {
        String sql = "SELECT account_no, type, amount FROM teller_queue ORDER BY position";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                TellerRequest r = new TellerRequest(
                        rs.getInt("account_no"),
                        TransactionType.valueOf(rs.getString("type")),
                        rs.getLong("amount"));
                if (queue.enqueue(r) == -1) {
                    throw new IllegalStateException("Saved queue exceeds the line capacity");
                }
            }
        }
    }
}