package com.auction.auth;

import com.auction.auth.utils.DBConnection;
import com.auction.commons.interfaces.AuthService;
import com.auction.commons.models.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDateTime;

/**
 * AuthServiceImpl using JDBC and BCrypt.
 */
public class AuthServiceImpl extends UnicastRemoteObject implements AuthService {

    private static final long serialVersionUID = 1L;

    // Table and column names are aligned with commons User entity (`user` table).
    private static final String TABLE = "user";
    
    private final PasswordEncoder passwordEncoder;

    public AuthServiceImpl() throws RemoteException {
        super();
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    @Override
    public synchronized boolean register(User user) throws RemoteException {
        if (user == null) throw new RemoteException("User cannot be null");
        if (isBlank(user.getEmail())) throw new RemoteException("Email cannot be null or empty");
        if (isBlank(user.getPassword())) throw new RemoteException("Password cannot be null or empty");
        if (isBlank(user.getName())) throw new RemoteException("Name cannot be null or empty");

        String email = user.getEmail().toLowerCase().trim();
        String role = user.getRole() != null ? user.getRole() : "bidder";
        String status = user.getStatus() != null ? user.getStatus() : "active";
        
        // Use BCrypt for hashing
        String passwordHash = passwordEncoder.encode(user.getPassword());
        
        LocalDateTime now = LocalDateTime.now();

        String checkSql = "SELECT id FROM " + TABLE + " WHERE email = ? AND deleted_at IS NULL";
        String insertSql = "INSERT INTO " + TABLE + " (name, email, password, phone_number, role, status, created_at, updated_at, deleted_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NULL)";

        try (Connection conn = DBConnection.getConnection()) {
            // Check existence
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return false;
                    }
                }
            }

            // Insert
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getName());
                ps.setString(2, email);
                ps.setString(3, passwordHash);
                ps.setString(4, user.getPhoneNumber());
                ps.setString(5, role);
                ps.setString(6, status);
                ps.setTimestamp(7, Timestamp.valueOf(now));
                ps.setTimestamp(8, Timestamp.valueOf(now));
                int affected = ps.executeUpdate();
                return affected == 1;
            }
        } catch (SQLException ex) {
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public User login(String email, String password) throws RemoteException {
        if (isBlank(email) || isBlank(password)) {
            return null;
        }

        email = email.toLowerCase().trim();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, name, email, password, phone_number, role, status, created_at, updated_at "
                    + "FROM " + TABLE + " WHERE email = ? AND deleted_at IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("password");
                        
                        // Use BCrypt to verify password
                        if (storedHash != null && passwordEncoder.matches(password, storedHash)) {
                            User u = new User();
                            u.setId(rs.getLong("id"));
                            u.setName(rs.getString("name"));
                            u.setEmail(rs.getString("email"));
                            u.setPhoneNumber(rs.getString("phone_number"));
                            u.setRole(rs.getString("role"));
                            u.setStatus(rs.getString("status"));
                            Timestamp c = rs.getTimestamp("created_at");
                            Timestamp up = rs.getTimestamp("updated_at");
                            if (c != null) u.setCreatedAt(c.toLocalDateTime());
                            if (up != null) u.setUpdatedAt(up.toLocalDateTime());
                            return u;
                        }
                    }
                }
            }
            return null;
        } catch (SQLException ex) {
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public boolean requestPasswordReset(String email) throws RemoteException {
        if (isBlank(email)) return false;
        email = email.toLowerCase().trim();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id FROM " + TABLE + " WHERE email = ? AND deleted_at IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next();
                }
            }
        } catch (SQLException ex) {
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public User getUserByEmail(String email) throws RemoteException {
        if (isBlank(email)) return null;
        email = email.toLowerCase().trim();
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT id, name, email, phone_number, role, status, created_at, updated_at "
                    + "FROM " + TABLE + " WHERE email = ? AND deleted_at IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        User u = new User();
                        u.setId(rs.getLong("id"));
                        u.setName(rs.getString("name"));
                        u.setEmail(rs.getString("email"));
                        u.setPhoneNumber(rs.getString("phone_number"));
                        u.setRole(rs.getString("role"));
                        u.setStatus(rs.getString("status"));
                        Timestamp c = rs.getTimestamp("created_at");
                        Timestamp up = rs.getTimestamp("updated_at");
                        if (c != null) u.setCreatedAt(c.toLocalDateTime());
                        if (up != null) u.setUpdatedAt(up.toLocalDateTime());
                        return u;
                    } else {
                        return null;
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public boolean updatePassword(String email, String newPassword) throws RemoteException {
        if (isBlank(email)) {
            throw new RemoteException("Email cannot be null or empty");
        }
        if (isBlank(newPassword)) {
            throw new RemoteException("Password cannot be null or empty");
        }

        email = email.toLowerCase().trim();
        String passwordHash = passwordEncoder.encode(newPassword);
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE " + TABLE + " SET password = ?, updated_at = ? WHERE email = ? AND deleted_at IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, passwordHash);
                ps.setTimestamp(2, Timestamp.valueOf(now));
                ps.setString(3, email);
                int affected = ps.executeUpdate();
                return affected == 1;
            }
        } catch (SQLException ex) {
            throw new RemoteException("Database error", ex);
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

