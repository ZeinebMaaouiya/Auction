package com.auction.auth;

import com.auction.auth.utils.DBConnection;
import com.auction.commons.interfaces.AuthService;
import com.auction.commons.models.User;
import com.auction.commons.models.Wallet;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Base64;

/**
 * AuthServiceImpl using JDBC and BCrypt.
 */
public class AuthServiceImpl extends UnicastRemoteObject implements AuthService {

    private static final long serialVersionUID = 1L;

    // Table and column names are aligned with commons User entity (`user` table).
    private static final String TABLE = "user";

    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthServiceImpl() throws RemoteException {
        super();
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

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        long userId = keys.getLong(1);
                        user.setId(userId);

                        // Auto-create wallet for new user
                        createWallet(userId);
                    }
                }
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
                }catch(SQLException ex){
                    throw new RemoteException("Database error", ex);
                }
            }catch(SQLException ex){
                throw new RemoteException("Database error", ex);
            }
        } catch (SQLException ex) {
            throw new RemoteException("Database error", ex);
        }
        return null;
    }

    @Override
    public String requestPasswordReset(String email) throws RemoteException {
        if (isBlank(email)) return null;
        email = email.toLowerCase().trim();
        Long userId = null;
        
        // First, get the user ID
        try (Connection conn = DBConnection.getConnection()) {
            String checkSql = "SELECT id, name FROM " + TABLE + " WHERE email = ? AND deleted_at IS NULL";
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        userId = rs.getLong("id");
                    } else {
                        return null; // User not found
                    }
                }
            }
        } catch (SQLException ex) {
            throw new RemoteException("Database error while finding user", ex);
        }

        // Now try to store the token
        try (Connection conn = DBConnection.getConnection()) {
            // Generate reset token
            String token = generateResetToken();
            LocalDateTime expiresAt = LocalDateTime.now().plusHours(1); // Token valid for 1 hour

            // Store token in database (assuming password_reset_token and password_reset_token_expires_at columns exist)
            String updateSql = "UPDATE " + TABLE + " SET password_reset_token = ?, password_reset_token_expires_at = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, token);
                ps.setTimestamp(2, Timestamp.valueOf(expiresAt));
                ps.setLong(3, userId);
                int updated = ps.executeUpdate();
                if (updated == 1) {
                    return token;
                }
                return null;
            }
        } catch (SQLException ex) {
            // If columns don't exist, try to create them automatically
            if (ex.getMessage().contains("password_reset_token") || ex.getMessage().contains("Unknown column")) {
                System.err.println("WARNING: password_reset_token columns don't exist. Attempting to create them...");
                try (Connection conn = DBConnection.getConnection()) {
                    // Try to create the columns
                    String alterSql1 = "ALTER TABLE " + TABLE + " ADD COLUMN password_reset_token VARCHAR(255) NULL";
                    String alterSql2 = "ALTER TABLE " + TABLE + " ADD COLUMN password_reset_token_expires_at TIMESTAMP NULL";
                    try (PreparedStatement ps1 = conn.prepareStatement(alterSql1);
                         PreparedStatement ps2 = conn.prepareStatement(alterSql2)) {
                        ps1.executeUpdate();
                        ps2.executeUpdate();
                        System.out.println("✓ Successfully created password_reset_token columns");
                        
                        // Now retry storing the token
                        String token = generateResetToken();
                        LocalDateTime expiresAt = LocalDateTime.now().plusHours(1);
                        String updateSql = "UPDATE " + TABLE + " SET password_reset_token = ?, password_reset_token_expires_at = ? WHERE id = ?";
                        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                            ps.setString(1, token);
                            ps.setTimestamp(2, Timestamp.valueOf(expiresAt));
                            ps.setLong(3, userId);
                            int updated = ps.executeUpdate();
                            if (updated == 1) {
                                return token;
                            }
                        }
                    } catch (SQLException createEx) {
                        System.err.println("ERROR: Failed to create password_reset_token columns: " + createEx.getMessage());
                        System.err.println("Please run the migration script manually: auth-server/database_migration_add_password_reset.sql");
                        // Still return a token so email can be sent, but it won't be validated
                        return generateResetToken();
                    }
                } catch (SQLException connEx) {
                    System.err.println("ERROR: Failed to get database connection: " + connEx.getMessage());
                    return generateResetToken();
                }
            }
            throw new RemoteException("Database error", ex);
        }
    }

    @Override
    public boolean resetPassword(String token, String newPassword) throws RemoteException {
        if (isBlank(token) || isBlank(newPassword)) return false;
        
        try (Connection conn = DBConnection.getConnection()) {
            // Find user by token and check if token is valid and not expired
            String sql = "SELECT id FROM " + TABLE 
                    + " WHERE password_reset_token = ? AND password_reset_token_expires_at > ? AND deleted_at IS NULL";
            Long userId = null;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, token);
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        userId = rs.getLong("id");
                    } else {
                        System.err.println("WARNING: Token not found or expired. Token: " + token.substring(0, Math.min(10, token.length())) + "...");
                        return false; // Token not found or expired
                    }
                }
            }

            // Update password and clear reset token
            String passwordHash =  passwordEncoder.encode(newPassword);
            String updateSql = "UPDATE " + TABLE 
                    + " SET password = ?, password_reset_token = NULL, password_reset_token_expires_at = NULL, updated_at = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, passwordHash);
                ps.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
                ps.setLong(3, userId);
                int updated = ps.executeUpdate();
                if (updated == 1) {
                    System.out.println("Password reset successful for user ID: " + userId);
                    return true;
                }
                return false;
            }
        } catch (SQLException ex) {
            // If columns don't exist, log error and return false
            if (ex.getMessage().contains("password_reset_token") || ex.getMessage().contains("Unknown column")) {
                System.err.println("ERROR: password_reset_token columns don't exist in database!");
                System.err.println("Please run the migration script: auth-server/database_migration_add_password_reset.sql");
                System.err.println("SQL Error: " + ex.getMessage());
                return false;
            }
            System.err.println("Database error during password reset: " + ex.getMessage());
            throw new RemoteException("Database error", ex);
        }
    }

    /**
     * Generate a secure random token for password reset
     */
    private String generateResetToken() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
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

    private Wallet createWallet(Long userId) throws SQLException {
        String sql = "INSERT INTO wallet (owner_id, balance, held_balance, created_at, updated_at) VALUES (?, 0, 0, ?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, userId);
            ps.setTimestamp(2, toTimestamp(now));
            ps.setTimestamp(3, toTimestamp(now));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    Wallet wallet = new Wallet();
                    wallet.setId(keys.getLong(1));
                    wallet.setOwnerId(userId);
                    wallet.setBalance(0F);
                    wallet.setHeldBalance(0F);
                    wallet.setCreatedAt(now);
                    wallet.setUpdatedAt(now);
                    return wallet;
                }
            }
        }
        return null;
    }

    private static Timestamp toTimestamp(LocalDateTime value) {
        return value == null ? null : Timestamp.valueOf(value);
    }
}

