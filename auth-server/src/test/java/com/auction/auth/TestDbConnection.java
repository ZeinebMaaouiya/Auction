package com.auction.auth;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestDbConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://switchback.proxy.rlwy.net:25777/railway"
                    + "?allowPublicKeyRetrieval=true"
                    + "&useSSL=false"
                    + "&serverTimezone=UTC";
    
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "VvlXTXPWxpdolaubrqRWDGoMDWTjAeVc";

    public static void main(String[] args) {
        System.out.println("Testing connection to: " + DEFAULT_URL);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(DEFAULT_URL, DEFAULT_USER, DEFAULT_PASSWORD)) {
                System.out.println("Successfully connected to database!");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("Driver not found: " + e.getMessage());
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("Connection failed: " + e.getMessage());
            System.exit(1);
        }
    }
}
