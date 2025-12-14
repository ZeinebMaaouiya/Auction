package com.auction.auth.impl;

import com.auction.commons.interfaces.AuthService;
import com.auction.commons.models.User;
import com.auction.auth.utils.DBConnection;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDateTime;
import java.security.MessageDigest;

/**
 * Simple AuthServiceImpl using JDBC.
 * Password hashing uses SHA-256 (for demo). Replace with BCrypt in production.
 */
public class AuthServiceImpl extends UnicastRemoteObject implements AuthService {

    private static final long serialVersionUID = 1L;

    public AuthServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public synchronized boolean register(User user) throws RemoteException {
        // #region agent log
        try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
            fw.write("{\"location\":\"AuthServiceImpl.java:27\",\"message\":\"Register called via RMI\",\"data\":{\"email\":\"" + (user.getEmail() != null ? user.getEmail() : "null") + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"RMI\"}\n");
        } catch (Exception e) {}
        // #endregion
        String email = user.getEmail().toLowerCase().trim();
        try (Connection conn = DBConnection.getConnection()) {
            // check exists
            String checkSql = "SELECT id FROM users WHERE email = ?";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return false; // already exists
                    }
                }
            }

            String insertSql = "INSERT INTO users (first_name, last_name, email, password_hash, phone, role, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getFirstName());
                ps.setString(2, user.getLastName());
                ps.setString(3, email);
                ps.setString(4, hash(user.getPasswordHash())); // passwordHash temporarily contains raw password when called by register
                ps.setString(5, user.getPhone());
                ps.setString(6, user.getRole() != null ? user.getRole() : "USER");
                ps.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));
                int affected = ps.executeUpdate();
                return affected == 1;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public User login(String email, String password) throws RemoteException {
        email = email.toLowerCase().trim();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, first_name, last_name, email, password_hash, phone, role, created_at FROM users WHERE email = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("password_hash");
                        if (storedHash != null && storedHash.equals(hash(password))) {
                            // build user (do not set passwordHash)
                            // #region agent log
                            try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                                fw.write("{\"location\":\"AuthServiceImpl.java:69\",\"message\":\"Password match, building user\",\"data\":{\"email\":\"" + email + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"LOGIN\"}\n");
                            } catch (Exception e) {}
                            // #endregion
                            User u = new User();
                            u.setId(rs.getLong("id"));
                            u.setFirstName(rs.getString("first_name"));
                            u.setLastName(rs.getString("last_name"));
                            u.setEmail(rs.getString("email"));
                            u.setPhone(rs.getString("phone"));
                            u.setRole(rs.getString("role"));
                            Timestamp t = rs.getTimestamp("created_at");
                            if (t != null) u.setCreatedAt(t.toLocalDateTime());
                            // #region agent log
                            try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                                fw.write("{\"location\":\"AuthServiceImpl.java:81\",\"message\":\"User built successfully\",\"data\":{\"userId\":\"" + u.getId() + "\",\"email\":\"" + u.getEmail() + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"LOGIN\"}\n");
                            } catch (Exception e) {}
                            // #endregion
                            return u;
                        }
                    }
                }
            }
            return null;
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public boolean requestPasswordReset(String email) throws RemoteException {
        // For demo: return true if email exists
        email = email.toLowerCase().trim();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id FROM users WHERE email = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public User getUserByEmail(String email) throws RemoteException {
        email = email.toLowerCase().trim();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, first_name, last_name, email, phone, role, created_at FROM users WHERE email = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        User u = new User();
                        u.setId(rs.getLong("id"));
                        u.setFirstName(rs.getString("first_name"));
                        u.setLastName(rs.getString("last_name"));
                        u.setEmail(rs.getString("email"));
                        u.setPhone(rs.getString("phone"));
                        u.setRole(rs.getString("role"));
                        Timestamp t = rs.getTimestamp("created_at");
                        if (t != null) u.setCreatedAt(t.toLocalDateTime());
                        return u;
                    } else {
                        return null;
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new RemoteException("Database error", ex);
        }
    }

    // SHA-256 hash function
    private static String hash(String input) {
        if (input == null) return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}

