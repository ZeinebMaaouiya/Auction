package com.auction.users;

import com.auction.commons.interfaces.UserService;
import com.auction.commons.models.User;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * RMI-based implementation that persists users in a relational database.
 * Defaults are compatible with the web-client MySQL config but can be
 * overridden via environment variables:
 *  - DB_URL (default: jdbc:mysql://localhost:3306/doas_db)
 *  - DB_USER (default: root)
 *  - DB_PASSWORD (default: "")
 */
public class UserServiceImpl extends UnicastRemoteObject implements UserService {

    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/doas_db";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    protected UserServiceImpl() throws RemoteException {
        super();
    }

    @Override
    public List<User> listUsers() throws RemoteException {
        String sql = "SELECT * FROM user WHERE deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new RemoteException("Failed to list users", e);
        }
    }

    @Override
    public User getUserById(int id) throws RemoteException {
        String sql = "SELECT * FROM user WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch user with id " + id, e);
        }
    }

    @Override
    public User createUser(User user) throws RemoteException {
        if (user == null) {
            throw new RemoteException("User cannot be null");
        }

        String sql = "INSERT INTO user (name, email, password, email_verified_at, role, status, phone_number, created_at, updated_at, deleted_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setTimestamp(4, toTimestamp(user.getEmailVerifiedAt()));
            ps.setString(5, user.getRole());
            ps.setString(6, user.getStatus());
            ps.setString(7, user.getPhoneNumber());
            ps.setTimestamp(8, toTimestamp(now));
            ps.setTimestamp(9, toTimestamp(now));
            ps.setTimestamp(10, null);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setId(keys.getLong(1));
                }
            }
            user.setCreatedAt(now);
            user.setUpdatedAt(now);
            user.setDeletedAt(null);
            return user;
        } catch (SQLException e) {
            throw new RemoteException("Failed to create user", e);
        }
    }

    @Override
    public User updateUser(User user) throws RemoteException {
        if (user == null || user.getId() == null) {
            throw new RemoteException("User and user id must be provided");
        }

        String sql = "UPDATE user SET name = ?, email = ?, password = ?, email_verified_at = ?, role = ?, status = ?, phone_number = ?, updated_at = ? "
                + "WHERE id = ? AND deleted_at IS NULL";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPassword());
            ps.setTimestamp(4, toTimestamp(user.getEmailVerifiedAt()));
            ps.setString(5, user.getRole());
            ps.setString(6, user.getStatus());
            ps.setString(7, user.getPhoneNumber());
            ps.setTimestamp(8, toTimestamp(now));
            ps.setLong(9, user.getId());

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new RemoteException("User with id " + user.getId() + " not found");
            }

            user.setUpdatedAt(now);
            return user;
        } catch (SQLException e) {
            throw new RemoteException("Failed to update user with id " + user.getId(), e);
        }
    }

    @Override
    public boolean deleteUser(int id) throws RemoteException {
        String sql = "UPDATE user SET deleted_at = ? WHERE id = ? AND deleted_at IS NULL";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, toTimestamp(now));
            ps.setInt(2, id);
            int updated = ps.executeUpdate();
            return updated > 0;
        } catch (SQLException e) {
            throw new RemoteException("Failed to delete user with id " + id, e);
        }
    }

    private Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", DEFAULT_URL);
        String user = System.getenv().getOrDefault("DB_USER", DEFAULT_USER);
        String password = System.getenv().getOrDefault("DB_PASSWORD", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, user, password);
    }

    private static Timestamp toTimestamp(LocalDateTime value) {
        return value == null ? null : Timestamp.valueOf(value);
    }

    private static LocalDateTime toLocalDateTime(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toLocalDateTime();
    }

    private static User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setEmailVerifiedAt(toLocalDateTime(rs.getTimestamp("email_verified_at")));
        user.setRole(rs.getString("role"));
        user.setStatus(rs.getString("status"));
        user.setPhoneNumber(rs.getString("phone_number"));
        user.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        user.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        user.setDeletedAt(toLocalDateTime(rs.getTimestamp("deleted_at")));
        return user;
    }
}