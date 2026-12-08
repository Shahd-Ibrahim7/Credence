package com.credence.repositories;

import com.credence.datastructures.TransactionLog;
import com.credence.datastructures.UndoStack;
import com.credence.models.Transaction;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UndoRepository {

    // بنحفظ أرقام المعاملات بس (position 0 = الأقدم)
    public void saveAll(Connection conn, UndoStack stack) throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM undo_stack");
        }
        String sql = "INSERT INTO undo_stack (position, transaction_no) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < stack.count(); i++) {
                ps.setInt(1, i);
                ps.setInt(2, stack.getAt(i).getTransactionNo());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // لازم الـ Log يتحمّل الأول. بنجيب نفس الـ object من الـ Log ونعمله push،
    // عشان الـ Undo يفضل يحدّث حالة المعاملة في الـ Log
    public void loadInto(Connection conn, UndoStack stack, TransactionLog log) throws SQLException {
        String sql = "SELECT transaction_no FROM undo_stack ORDER BY position";
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                int no = rs.getInt("transaction_no");
                Transaction t = log.findByTransactionNo(no);
                if (t == null) {
                    throw new IllegalStateException("Undo stack refers to missing transaction #" + no);
                }
                if (!stack.push(t)) {
                    throw new IllegalStateException("Saved undo history exceeds the stack capacity");
                }
            }
        }
    }
}