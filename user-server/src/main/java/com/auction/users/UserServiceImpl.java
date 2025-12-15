package com.auction.users;

import com.auction.commons.interfaces.UserService;
import com.auction.commons.models.User;
import com.auction.commons.models.Wallet;
import com.auction.commons.models.WalletTransaction;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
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

    private static final String DEFAULT_URL =
            "jdbc:mysql://switchback.proxy.rlwy.net:25777/railway"
                    + "?allowPublicKeyRetrieval=true"
                    + "&useSSL=false"
                    + "&serverTimezone=UTC";

    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "VvlXTXPWxpdolaubrqRWDGoMDWTjAeVc";

    
    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    protected UserServiceImpl() throws RemoteException {
        super();
    }

    // ==================== USER METHODS ====================

    @Override
    public List<User> listUsers() throws RemoteException {
        String sql = "SELECT * FROM user WHERE deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(mapRowToUser(rs));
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
                    return mapRowToUser(rs);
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
            // Hash password before storing
            String hashedPassword = passwordEncoder.encode(user.getPassword());
            ps.setString(3, hashedPassword);
            ps.setTimestamp(4, toTimestamp(user.getEmailVerifiedAt()));
            ps.setString(5, user.getRole() != null ? user.getRole() : "bidder");
            ps.setString(6, user.getStatus() != null ? user.getStatus() : "active");
            ps.setString(7, user.getPhoneNumber());
            ps.setTimestamp(8, toTimestamp(now));
            ps.setTimestamp(9, toTimestamp(now));
            ps.setTimestamp(10, null);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long userId = keys.getLong(1);
                    user.setId(userId);

                    // Auto-create wallet for new user
                    createWallet(userId);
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
            
            // Hash password if provided (not empty or null)
            String passwordToStore;
            if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
                passwordToStore = passwordEncoder.encode(user.getPassword());
            } else {
                // If no password provided, get existing password from DB
                passwordToStore = getExistingPassword(conn, user.getId());
            }
            ps.setString(3, passwordToStore);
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
    
    /**
     * Helper method to get existing password from database
     */
    private String getExistingPassword(Connection conn, Long userId) throws SQLException {
        String sql = "SELECT password FROM user WHERE id = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("password");
                }
            }
        }
        return null;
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

    // ==================== WALLET METHODS ====================

    @Override
    public Wallet getWalletByUserId(Long userId) throws RemoteException {
        if (userId == null || userId <= 0) {
            throw new RemoteException("Invalid user ID");
        }

        String sql = "SELECT * FROM wallet WHERE owner_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToWallet(rs);
                }
                throw new RemoteException("Wallet not found for user: " + userId);
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch wallet for user: " + userId, e);
        }
    }

    @Override
    public List<WalletTransaction> getTransactions() throws RemoteException {
        String sql = "SELECT * FROM wallet_transaction ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<WalletTransaction> transactions = new ArrayList<>();
            while (rs.next()) {
                transactions.add(mapRowToWalletTransaction(rs));
            }
            return transactions;
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch transactions", e);
        }
    }

    @Override
    public List<WalletTransaction> getWalletTransactions(Long walletId) throws RemoteException {
        if (walletId == null || walletId <= 0) {
            throw new RemoteException("Invalid wallet ID");
        }

        String sql = "SELECT * FROM wallet_transaction WHERE wallet_id = ? ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, walletId);
            try (ResultSet rs = ps.executeQuery()) {
                List<WalletTransaction> transactions = new ArrayList<>();
                while (rs.next()) {
                    transactions.add(mapRowToWalletTransaction(rs));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch transactions for wallet: " + walletId, e);
        }
    }

    @Override
    public List<WalletTransaction> getWalletTransactions(Long walletId, int limit) throws RemoteException {
        if (walletId == null || walletId <= 0) {
            throw new RemoteException("Invalid wallet ID");
        }
        if (limit <= 0) {
            throw new RemoteException("Limit must be greater than 0");
        }

        String sql = "SELECT * FROM wallet_transaction WHERE wallet_id = ? ORDER BY created_at DESC LIMIT ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, walletId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                List<WalletTransaction> transactions = new ArrayList<>();
                while (rs.next()) {
                    transactions.add(mapRowToWalletTransaction(rs));
                }
                return transactions;
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch transactions for wallet: " + walletId, e);
        }
    }

    @Override
    public WalletTransaction createTransaction(Long walletId, Float amount, String type, String comment) throws RemoteException {
        if (walletId == null || walletId <= 0) {
            throw new RemoteException("Invalid wallet ID");
        }
        if (amount == null || amount <= 0) {
            throw new RemoteException("Amount must be greater than 0");
        }
        if (type == null || type.isEmpty()) {
            throw new RemoteException("Transaction type is required");
        }

        // Validate transaction type
        String[] validTypes = {"deposit", "withdrawal", "adjustment", "bid_hold", "bid_release", "payment"};
        boolean isValidType = false;
        for (String validType : validTypes) {
            if (validType.equals(type)) {
                isValidType = true;
                break;
            }
        }
        if (!isValidType) {
            throw new RemoteException("Invalid transaction type: " + type);
        }

        String sql = "INSERT INTO wallet_transaction (wallet_id, amount, type, comment, created_at) VALUES (?, ?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, walletId);
            ps.setFloat(2, amount);
            ps.setString(3, type);
            ps.setString(4, comment);
            ps.setTimestamp(5, toTimestamp(now));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    WalletTransaction transaction = new WalletTransaction();
                    transaction.setId(keys.getLong(1));
                    transaction.setWalletId(walletId);
                    transaction.setAmount(amount);
                    transaction.setType(type);
                    transaction.setComment(comment);
                    transaction.setCreatedAt(now);
                    return transaction;
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RemoteException("Failed to create transaction", e);
        }
    }

    @Override
    public Wallet fundWallet(Long userId, Float amount, String comment) throws RemoteException {
        if (userId == null || userId <= 0) {
            throw new RemoteException("Invalid user ID");
        }
        if (amount == null || amount <= 0) {
            throw new RemoteException("Amount must be greater than 0");
        }

        try {
            // Get user's wallet
            Wallet wallet = getWalletByUserId(userId);

            // Update balance
            wallet.setBalance(wallet.getBalance() + amount);
            wallet.setUpdatedAt(LocalDateTime.now());
            updateWallet(wallet);

            // Create transaction record
            String txComment = comment != null ? comment : "Wallet funding";
            createTransaction(wallet.getId(), amount, "deposit", txComment);

            return wallet;
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Error funding wallet for user: " + userId, e);
        }
    }

    @Override
    public Wallet withdrawFromWallet(Long userId, Float amount, String comment) throws RemoteException {
        if (userId == null || userId <= 0) {
            throw new RemoteException("Invalid user ID");
        }
        if (amount == null || amount <= 0) {
            throw new RemoteException("Amount must be greater than 0");
        }

        try {
            // Get user's wallet
            Wallet wallet = getWalletByUserId(userId);

            // Check sufficient balance
            if (wallet.getBalance() < amount) {
                throw new RemoteException("Insufficient balance. Available: " + wallet.getBalance() + ", Requested: " + amount);
            }

            // Update balance
            wallet.setBalance(wallet.getBalance() - amount);
            wallet.setUpdatedAt(LocalDateTime.now());
            updateWallet(wallet);

            // Create transaction record
            String txComment = comment != null ? comment : "Wallet withdrawal";
            createTransaction(wallet.getId(), amount, "withdrawal", txComment);

            return wallet;
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Error withdrawing from wallet for user: " + userId, e);
        }
    }

    @Override
    public Wallet holdBalanceForBid(Long userId, Float amount, Long auctionId) throws RemoteException {
        if (userId == null || userId <= 0) {
            throw new RemoteException("Invalid user ID");
        }
        if (amount == null || amount <= 0) {
            throw new RemoteException("Amount must be greater than 0");
        }

        try {
            // Get user's wallet
            Wallet wallet = getWalletByUserId(userId);

            // Check sufficient available balance
            if (wallet.getBalance() < amount) {
                throw new RemoteException("Insufficient balance for bid. Available: " + wallet.getBalance() + ", Required: " + amount);
            }

            // Hold the balance
            wallet.setBalance(wallet.getBalance() - amount);
            wallet.setHeldBalance(wallet.getHeldBalance() + amount);
            wallet.setUpdatedAt(LocalDateTime.now());
            updateWallet(wallet);

            // Create transaction record
            String txComment = "Held for auction " + auctionId;
            createTransaction(wallet.getId(), amount, "bid_hold", txComment);

            return wallet;
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Error holding balance for bid", e);
        }
    }

    @Override
    public Wallet releaseHeldBalance(Long userId, Float amount, Long auctionId) throws RemoteException {
        if (userId == null || userId <= 0) {
            throw new RemoteException("Invalid user ID");
        }
        if (amount == null || amount <= 0) {
            throw new RemoteException("Amount must be greater than 0");
        }

        try {
            // Get user's wallet
            Wallet wallet = getWalletByUserId(userId);

            // Check sufficient held balance
            if (wallet.getHeldBalance() < amount) {
                throw new RemoteException("Insufficient held balance. Available: " + wallet.getHeldBalance() + ", Requested: " + amount);
            }

            // Release the held balance
            wallet.setHeldBalance(wallet.getHeldBalance() - amount);
            wallet.setBalance(wallet.getBalance() + amount);
            wallet.setUpdatedAt(LocalDateTime.now());
            updateWallet(wallet);

            // Create transaction record
            String txComment = "Released from auction " + auctionId;
            createTransaction(wallet.getId(), amount, "bid_release", txComment);

            return wallet;
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Error releasing held balance", e);
        }
    }

    @Override
    public Float getAvailableBalance(Long userId) throws RemoteException {
        if (userId == null || userId <= 0) {
            throw new RemoteException("Invalid user ID");
        }

        try {
            Wallet wallet = getWalletByUserId(userId);
            return wallet.getBalance();
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Error fetching available balance", e);
        }
    }

    @Override
    public Float getHeldBalance(Long userId) throws RemoteException {
        if (userId == null || userId <= 0) {
            throw new RemoteException("Invalid user ID");
        }

        try {
            Wallet wallet = getWalletByUserId(userId);
            return wallet.getHeldBalance();
        } catch (RemoteException e) {
            throw e;
        } catch (Exception e) {
            throw new RemoteException("Error fetching held balance", e);
        }
    }

    // ==================== HELPER METHODS ====================

    private Wallet updateWallet(Wallet wallet) throws SQLException {
        String sql = "UPDATE wallet SET balance = ?, held_balance = ?, updated_at = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setFloat(1, wallet.getBalance());
            ps.setFloat(2, wallet.getHeldBalance());
            ps.setTimestamp(3, toTimestamp(wallet.getUpdatedAt()));
            ps.setLong(4, wallet.getId());

            ps.executeUpdate();
        }
        return wallet;
    }

    private Wallet createWallet(Long userId) throws SQLException {
        String sql = "INSERT INTO wallet (owner_id, balance, held_balance, created_at, updated_at) VALUES (?, 0, 0, ?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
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

    private static User mapRowToUser(ResultSet rs) throws SQLException {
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

    private static Wallet mapRowToWallet(ResultSet rs) throws SQLException {
        Wallet wallet = new Wallet();
        wallet.setId(rs.getLong("id"));
        wallet.setOwnerId(rs.getLong("owner_id"));
        wallet.setBalance(rs.getFloat("balance"));
        wallet.setHeldBalance(rs.getFloat("held_balance"));
        wallet.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        wallet.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return wallet;
    }

    private static WalletTransaction mapRowToWalletTransaction(ResultSet rs) throws SQLException {
        WalletTransaction transaction = new WalletTransaction();
        transaction.setId(rs.getLong("id"));
        transaction.setWalletId(rs.getLong("wallet_id"));
        transaction.setAmount(rs.getFloat("amount"));
        transaction.setType(rs.getString("type"));
        transaction.setComment(rs.getString("comment"));
        transaction.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        return transaction;
    }
}