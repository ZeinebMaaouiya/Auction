package com.auction.auth;

import com.auction.auth.utils.DBConnection;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class UpdatePassword {
    public static void main(String[] args) {
        String email = "nada1@gmail.com";
        String newPassword = "1234";
        
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String newHash = encoder.encode(newPassword);
        
        System.out.println("Updating password for: " + email);
        System.out.println("New Hash: " + newHash);
        
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE user SET password = ? WHERE email = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, newHash);
                ps.setString(2, email);
                int rows = ps.executeUpdate();
                if (rows > 0) {
                    System.out.println("Password updated successfully!");
                } else {
                    System.out.println("User not found or update failed.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
