package com.auction.auth;

import com.auction.auth.utils.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class InspectUser {
    public static void main(String[] args) {
        String email = "nada1@gmail.com";
        System.out.println("Inspecting user: " + email);
        
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, name, email, password, role, status FROM user WHERE email = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        System.out.println("User Found:");
                        System.out.println("ID: " + rs.getLong("id"));
                        System.out.println("Name: " + rs.getString("name"));
                        System.out.println("Email: " + rs.getString("email"));
                        System.out.println("Password Hash: " + rs.getString("password"));
                        System.out.println("Role: " + rs.getString("role"));
                        System.out.println("Status: " + rs.getString("status"));
                    } else {
                        System.out.println("User not found!");
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
