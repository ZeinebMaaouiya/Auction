package com.auction.auth.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Railway database configuration
    // Can be overridden via system properties or environment variables
    private static final String DEFAULT_URL =
            "jdbc:mysql://switchback.proxy.rlwy.net:25777/railway"
                    + "?allowPublicKeyRetrieval=true"
                    + "&useSSL=false"
                    + "&serverTimezone=UTC";
    
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "VvlXTXPWxpdolaubrqRWDGoMDWTjAeVc";
    
    private static final String DB_URL = System.getProperty("db.url", 
        System.getenv("DB_URL") != null ? System.getenv("DB_URL") : DEFAULT_URL);
    private static final String DB_USER = System.getProperty("db.user", 
        System.getenv("DB_USER") != null ? System.getenv("DB_USER") : DEFAULT_USER);
    private static final String DB_PASS = System.getProperty("db.pass", 
        System.getenv("DB_PASS") != null ? System.getenv("DB_PASS") : DEFAULT_PASSWORD);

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

