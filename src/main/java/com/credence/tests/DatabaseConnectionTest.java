package com.credence.tests;

import com.credence.database.DatabaseConnection;
import com.credence.database.DatabaseInitializer;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseConnectionTest {
    public static void main(String[] args) {
        System.out.println("available: " + DatabaseConnection.isAvailable());
        try {
            DatabaseInitializer.createTables();
            System.out.println("tables created");

            try (Connection c = DatabaseConnection.open();
                 Statement st = c.createStatement();
                 ResultSet rs = st.executeQuery("SHOW TABLES")) {
                while (rs.next()) {
                    System.out.println("table: " + rs.getString(1));
                }
            }
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
        }
    }
}