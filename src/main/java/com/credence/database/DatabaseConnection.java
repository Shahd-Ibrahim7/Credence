package com.credence.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private DatabaseConnection() {}

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/credence_db?useSSL=false&allowPublicKeyRetrieval=true"
            + "&connectTimeout=3000&characterEncoding=utf8";

    private static final Properties PROPS = loadProperties();

    private static Properties loadProperties() {
        Properties p = new Properties();
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (in != null) p.load(in);
        } catch (IOException e) {
            // نكمل بالقيم الافتراضية
        }
        return p;
    }

    public static Connection open() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url", DEFAULT_URL),
                PROPS.getProperty("db.user", "root"),
                PROPS.getProperty("db.password", ""));
    }

    // بنستخدمها عند بداية البرنامج: لو false يشتغل بدون Persistence
    @SuppressWarnings({"unused", "try"})   // the connection is only opened to test that it works
    public static boolean isAvailable() {
        try (Connection c = open()) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}