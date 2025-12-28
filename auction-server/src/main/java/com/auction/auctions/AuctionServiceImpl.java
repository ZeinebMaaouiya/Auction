package com.auction.auctions;

import com.auction.commons.interfaces.AuctionService;
import com.auction.commons.models.Auction;
import jakarta.persistence.Id;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuctionServiceImpl extends UnicastRemoteObject implements AuctionService {
    // Railway database configuration
    private static final String DEFAULT_URL =
            "jdbc:mysql://switchback.proxy.rlwy.net:25777/railway"
                    + "?allowPublicKeyRetrieval=true"
                    + "&useSSL=false"
                    + "&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "VvlXTXPWxpdolaubrqRWDGoMDWTjAeVc";

    protected AuctionServiceImpl() throws RemoteException {
        super();
    }

    // ==================== BASIC CRUD ====================

    @Override
    public Auction create(Auction auction) throws RemoteException {
        if (auction == null) {
            throw new RemoteException("Auction cannot be null");
        }

        validateAuction(auction);

        String sql = "INSERT INTO auction (title, description, cover, category, starting_price, " +
                "start_time, end_time, current_price, winner_id, created_at, updated_at, deleted_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        LocalDateTime now = LocalDateTime.now();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, auction.getTitle());
            ps.setString(2, auction.getDescription());
            ps.setString(3, auction.getCover());
            ps.setString(4, auction.getCategory());
            ps.setDouble(5, auction.getStartingPrice());
            ps.setTimestamp(6, toTimestamp(auction.getStartTime()));
            ps.setTimestamp(7, toTimestamp(auction.getEndTime()));

            // Set current price to starting price if not provided
            Double currentPrice = auction.getCurrentPrice() != null ?
                    auction.getCurrentPrice() : auction.getStartingPrice();
            ps.setDouble(8, currentPrice);

            ps.setObject(9, auction.getWinnerId());
            ps.setTimestamp(10, toTimestamp(now));
            ps.setTimestamp(11, toTimestamp(now));
            ps.setTimestamp(12, null);

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    Long auctionId = keys.getLong(1);
                    auction.setId(auctionId);
                }
            }

            auction.setCurrentPrice(currentPrice);
            auction.setCreatedAt(now);
            auction.setUpdatedAt(now);
            auction.setDeletedAt(null);
            return auction;
        } catch (SQLException e) {
            throw new RemoteException("Failed to create auction", e);
        }
    }

    @Override
    public Auction findById(Long id) throws RemoteException {
        if (id == null) {
            throw new RemoteException("ID cannot be null");
        }

        String sql = "SELECT * FROM auction WHERE id = ? AND deleted_at IS NULL";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToAuction(rs);
                }
                return null;  // Return null instead of Optional.empty()
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch auction with id " + id, e);
        }
    }

    @Override
    public List<Auction> findAll() throws RemoteException {
        String sql = "SELECT * FROM auction WHERE deleted_at IS NULL ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Auction> auctions = new ArrayList<>();
            while (rs.next()) {
                auctions.add(mapRowToAuction(rs));
            }
            return auctions;
        } catch (SQLException e) {
            throw new RemoteException("Failed to list auctions", e);
        }
    }

    @Override
    public Auction update(Long id, Auction auctionDetails) throws RemoteException {
        if (id == null || auctionDetails == null) {
            throw new RemoteException("ID and auction details must be provided");
        }

        // First, get the existing auction to preserve fields not being updated
        Auction existingAuction = findById(id);

        String sql = "UPDATE auction SET title = ?, description = ?, cover = ?, category = ?, " +
                "starting_price = ?, start_time = ?, end_time = ?, current_price = ?, " +
                "winner_id = ?, updated_at = ? WHERE id = ? AND deleted_at IS NULL";

        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, auctionDetails.getTitle() != null ?
                    auctionDetails.getTitle() : existingAuction.getTitle());
            ps.setString(2, auctionDetails.getDescription() != null ?
                    auctionDetails.getDescription() : existingAuction.getDescription());
            ps.setString(3, auctionDetails.getCover() != null ?
                    auctionDetails.getCover() : existingAuction.getCover());
            ps.setString(4, auctionDetails.getCategory() != null ?
                    auctionDetails.getCategory() : existingAuction.getCategory());
            ps.setDouble(5, auctionDetails.getStartingPrice() != null ?
                    auctionDetails.getStartingPrice() : existingAuction.getStartingPrice());
            ps.setTimestamp(6, toTimestamp(auctionDetails.getStartTime() != null ?
                    auctionDetails.getStartTime() : existingAuction.getStartTime()));
            ps.setTimestamp(7, toTimestamp(auctionDetails.getEndTime() != null ?
                    auctionDetails.getEndTime() : existingAuction.getEndTime()));
            ps.setDouble(8, auctionDetails.getCurrentPrice() != null ?
                    auctionDetails.getCurrentPrice() : existingAuction.getCurrentPrice());
            ps.setObject(9, auctionDetails.getWinnerId() != null ?
                    auctionDetails.getWinnerId() : existingAuction.getWinnerId());
            ps.setTimestamp(10, toTimestamp(now));
            ps.setLong(11, id);

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new RemoteException("Auction with id " + id + " not found or already deleted");
            }

            // Return updated auction
            auctionDetails.setId(id);
            auctionDetails.setUpdatedAt(now);
            return auctionDetails;
        } catch (SQLException e) {
            throw new RemoteException("Failed to update auction with id " + id, e);
        }
    }

    @Override
    public void delete(Long id) throws RemoteException {
        hardDelete(id);
    }

    @Override
    public void softDelete(Long id) throws RemoteException {
        if (id == null) {
            throw new RemoteException("ID cannot be null");
        }

        String sql = "UPDATE auction SET deleted_at = ?, updated_at = ? WHERE id = ? AND deleted_at IS NULL";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, toTimestamp(now));
            ps.setTimestamp(2, toTimestamp(now));
            ps.setLong(3, id);

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new RemoteException("Auction with id " + id + " not found or already deleted");
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to soft delete auction with id " + id, e);
        }
    }

    // ==================== ESSENTIAL FINDERS ====================

    @Override
    public List<Auction> findByCategory(String category) throws RemoteException {
        if (category == null || category.trim().isEmpty()) {
            throw new RemoteException("Category cannot be null or empty");
        }

        String sql = "SELECT * FROM auction WHERE category = ? AND deleted_at IS NULL ORDER BY created_at DESC";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, category);
            try (ResultSet rs = ps.executeQuery()) {
                List<Auction> auctions = new ArrayList<>();
                while (rs.next()) {
                    auctions.add(mapRowToAuction(rs));
                }
                return auctions;
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch auctions by category: " + category, e);
        }
    }

    @Override
    public List<Auction> findActiveAuctions() throws RemoteException {
        String sql = "SELECT * FROM auction WHERE deleted_at IS NULL " +
                "AND start_time <= ? AND end_time >= ? " +
                "ORDER BY end_time ASC";

        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setTimestamp(1, toTimestamp(now));
            ps.setTimestamp(2, toTimestamp(now));

            try (ResultSet rs = ps.executeQuery()) {
                List<Auction> auctions = new ArrayList<>();
                while (rs.next()) {
                    auctions.add(mapRowToAuction(rs));
                }
                return auctions;
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to fetch active auctions", e);
        }
    }

    // ==================== ESSENTIAL BUSINESS LOGIC ====================

    @Override
    public boolean placeBid(Long auctionId, Double bidAmount, Long bidderId) throws RemoteException {
        if (auctionId == null || bidAmount == null || bidderId == null) {
            throw new RemoteException("Auction ID, bid amount, and bidder ID cannot be null");
        }

        if (bidAmount <= 0) {
            throw new RemoteException("Bid amount must be greater than 0");
        }

        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Check if auction exists and is active
            Auction auction = findById(auctionId);

            if (!isAuctionActive(auctionId)) {
                throw new RemoteException("Auction is not active");
            }

            // 2. Check if bid is higher than current price
            if (bidAmount <= auction.getCurrentPrice()) {
                throw new RemoteException("Bid amount must be higher than current price: " + auction.getCurrentPrice());
            }

            // 3. Update auction with new bid
            String updateSql = "UPDATE auction SET current_price = ?, updated_at = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setDouble(1, bidAmount);
                ps.setTimestamp(2, toTimestamp(LocalDateTime.now()));
                ps.setLong(3, auctionId);

                int updated = ps.executeUpdate();
                if (updated == 0) {
                    throw new RemoteException("Failed to update auction bid");
                }
            }

            // 4. Create bid record - Ensure table name matches (using 'bid' based on entity)
            String bidSql = "INSERT INTO bid (auction_id, bidder_id, amount, created_at) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(bidSql)) {
                ps.setLong(1, auctionId);
                ps.setLong(2, bidderId);
                ps.setDouble(3, bidAmount);
                ps.setTimestamp(4, toTimestamp(LocalDateTime.now()));
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new RemoteException("Failed to rollback transaction", ex);
                }
            }
            throw new RemoteException("Failed to place bid: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    // Log error
                }
            }
        }
    }

    @Override
    public void setWinner(Long auctionId, Long winnerId) throws RemoteException {
        if (auctionId == null || winnerId == null) {
            throw new RemoteException("Auction ID and winner ID cannot be null");
        }

        // First, verify auction exists and has ended
        /* Auction auction = findById(auctionId);

        if (!hasAuctionEnded(auctionId)) {
            throw new RemoteException("Cannot set winner for auction that hasn't ended");
        } */

        String sql = "UPDATE auction SET winner_id = ?, updated_at = ? WHERE id = ?";
        LocalDateTime now = LocalDateTime.now();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, winnerId);
            ps.setTimestamp(2, toTimestamp(now));
            ps.setLong(3, auctionId);

            int updated = ps.executeUpdate();
            if (updated == 0) {
                throw new RemoteException("Failed to set winner for auction: " + auctionId);
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to set winner for auction: " + auctionId, e);
        }
    }

    @Override
    public boolean isAuctionActive(Long id) throws RemoteException {
        if (id == null) {
            throw new RemoteException("ID cannot be null");
        }

        Auction auction = findById(id);

        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(auction.getStartTime()) && now.isBefore(auction.getEndTime());
    }

    // ==================== HELPER METHODS ====================

    private void validateAuction(Auction auction) throws RemoteException {
        if (auction.getTitle() == null || auction.getTitle().trim().isEmpty()) {
            throw new RemoteException("Auction title is required");
        }

        if (auction.getStartingPrice() == null || auction.getStartingPrice() <= 0) {
            throw new RemoteException("Starting price must be greater than 0");
        }

        if (auction.getStartTime() == null) {
            throw new RemoteException("Start time is required");
        }

        if (auction.getEndTime() == null) {
            throw new RemoteException("End time is required");
        }

        if (auction.getEndTime().isBefore(auction.getStartTime())) {
            throw new RemoteException("End time must be after start time");
        }

        if (auction.getStartTime().isBefore(LocalDateTime.now())) {
            throw new RemoteException("Start time cannot be in the past");
        }
    }

    private void hardDelete(Long id) throws RemoteException {
        if (id == null) {
            throw new RemoteException("ID cannot be null");
        }

        String sql = "DELETE FROM auction WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            int deleted = ps.executeUpdate();
            if (deleted == 0) {
                throw new RemoteException("Auction with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RemoteException("Failed to delete auction with id " + id, e);
        }
    }

    private boolean hasAuctionEnded(Long auctionId) throws RemoteException {
        Auction auction = findById(auctionId);

        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(auction.getEndTime());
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

    private static Auction mapRowToAuction(ResultSet rs) throws SQLException {
        Auction auction = new Auction();
        auction.setId(rs.getLong("id"));
        auction.setTitle(rs.getString("title"));
        auction.setDescription(rs.getString("description"));
        auction.setCover(rs.getString("cover"));
        auction.setCategory(rs.getString("category"));
        auction.setStartingPrice(rs.getDouble("starting_price"));
        auction.setStartTime(toLocalDateTime(rs.getTimestamp("start_time")));
        auction.setEndTime(toLocalDateTime(rs.getTimestamp("end_time")));
        auction.setCurrentPrice(rs.getDouble("current_price"));

        Long winnerId = rs.getLong("winner_id");
        if (!rs.wasNull()) {
            auction.setWinnerId(winnerId);
        }

        auction.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        auction.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));

        Timestamp deletedAt = rs.getTimestamp("deleted_at");
        if (deletedAt != null) {
            auction.setDeletedAt(deletedAt.toLocalDateTime());
        }

        return auction;
    }
}