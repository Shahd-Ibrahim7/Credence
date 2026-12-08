package com.credence.database;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {}

    // بيعمل الجداول لو مش موجودة (آمن إنه يتشغل كل مرة)
    public static void createTables() throws SQLException, IOException {
        String script = readSchema();
        try (Connection conn = DatabaseConnection.open();
             Statement st = conn.createStatement()) {
            for (String sql : script.split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql);
                }
            }
        }
    }

    private static String readSchema() throws IOException {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream("/schema.sql")) {
            if (in == null) throw new IOException("schema.sql not found in resources");
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder();
            for (String line : text.split("\\R")) {
                if (!line.trim().startsWith("--")) sb.append(line).append('\n');   // نشيل سطور الكومنت
            }
            return sb.toString();
        }
    }
}