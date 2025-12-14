package com.auction.auth.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Update these values to your local DB
    // Try to get from system properties, environment variables, or use defaults
    // Default matches web-client configuration (empty password)
    private static final String DB_URL = System.getProperty("db.url", 
        System.getenv("DB_URL") != null ? System.getenv("DB_URL") : 
        "jdbc:mysql://localhost:3306/distributed_auction?useSSL=false&serverTimezone=UTC");
    private static final String DB_USER = System.getProperty("db.user", 
        System.getenv("DB_USER") != null ? System.getenv("DB_USER") : "root");
    private static final String DB_PASS = System.getProperty("db.pass", 
        System.getenv("DB_PASS") != null ? System.getenv("DB_PASS") : ""); // Empty password to match web-client

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found.");
            e.printStackTrace();
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }
}

