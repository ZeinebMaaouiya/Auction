package com.auction.web.service;

import com.auction.commons.interfaces.AuctionService;
import com.auction.commons.models.Auction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

@Service
public class AuctionFacade {

    private static final Logger LOGGER = Logger.getLogger(AuctionFacade.class.getName());

    @Autowired(required = false)
    private AuctionService auctionService;

    // ==================== BASIC CRUD ====================

    public Auction create(Auction auction) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Creating new auction: " + auction.getTitle());
            return auctionService.create(auction);
        } catch (RemoteException e) {
            LOGGER.severe("Error creating auction: " + e.getMessage());
            throw e;
        }
    }


    public Auction findById(Long id) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available.");
        }
        try {
            LOGGER.info("Fetching auction with id: " + id);
            return auctionService.findById(id);  // Direct return, might be null
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching auction: " + e.getMessage());
            throw e;
        }
    }

    public List<Auction> findAll() throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Fetching all auctions");
            return auctionService.findAll();
        } catch (RemoteException e) {
            LOGGER.severe("Error listing auctions: " + e.getMessage());
            throw e;
        }
    }

    public Auction update(Long id, Auction auction) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Updating auction with id: " + id);
            return auctionService.update(id, auction);
        } catch (RemoteException e) {
            LOGGER.severe("Error updating auction: " + e.getMessage());
            throw e;
        }
    }

    public void delete(Long id) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Deleting auction with id: " + id);
            auctionService.delete(id);
        } catch (RemoteException e) {
            LOGGER.severe("Error deleting auction: " + e.getMessage());
            throw e;
        }
    }

    public void softDelete(Long id) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Soft deleting auction with id: " + id);
            auctionService.softDelete(id);
        } catch (RemoteException e) {
            LOGGER.severe("Error soft deleting auction: " + e.getMessage());
            throw e;
        }
    }

    // ==================== ESSENTIAL FINDERS ====================

    public List<Auction> findByCategory(String category) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Fetching auctions by category: " + category);
            return auctionService.findByCategory(category);
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching auctions by category: " + e.getMessage());
            throw e;
        }
    }

    public List<Auction> findActiveAuctions() throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Fetching active auctions");
            return auctionService.findActiveAuctions();
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching active auctions: " + e.getMessage());
            throw e;
        }
    }

    // ==================== ESSENTIAL BUSINESS LOGIC ====================

    public boolean placeBid(Long auctionId, Double bidAmount, Long bidderId) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info(String.format("Placing bid on auction %s: amount=%s, bidder=%s",
                    auctionId, bidAmount, bidderId));
            return auctionService.placeBid(auctionId, bidAmount, bidderId);
        } catch (RemoteException e) {
            LOGGER.severe("Error placing bid: " + e.getMessage());
            throw e;
        }
    }

    public void setWinner(Long auctionId, Long winnerId) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info(String.format("Setting winner for auction %s: winner=%s",
                    auctionId, winnerId));
            auctionService.setWinner(auctionId, winnerId);
        } catch (RemoteException e) {
            LOGGER.severe("Error setting winner: " + e.getMessage());
            throw e;
        }
    }

    public boolean isAuctionActive(Long id) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Checking if auction is active: " + id);
            return auctionService.isAuctionActive(id);
        } catch (RemoteException e) {
            LOGGER.severe("Error checking auction status: " + e.getMessage());
            throw e;
        }
    }

    // ==================== ADDITIONAL HELPER METHODS ====================

    /**
     * Get auction by ID with null check
     */
    public Auction getAuctionById(Long id) throws RemoteException {
        Auction auction = findById(id);
        if (auction==null) {
            throw new RemoteException("Auction not found with id: " + id);
        }
        return auction;
    }

    /**
     * Create multiple auctions
     */
    public void createAuctions(List<Auction> auctions) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            LOGGER.info("Creating " + auctions.size() + " auctions");
            for (Auction auction : auctions) {
                auctionService.create(auction);
            }
        } catch (RemoteException e) {
            LOGGER.severe("Error creating multiple auctions: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Search auctions with multiple criteria
     */
    public List<Auction> searchAuctions(String keyword, String category, Double minPrice, Double maxPrice)
            throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }

        List<Auction> results = new ArrayList<>();
        List<Auction> allAuctions = findAll();

        for (Auction auction : allAuctions) {
            boolean matches = true;

            // Keyword search in title or description
            if (keyword != null && !keyword.trim().isEmpty()) {
                String searchTerm = keyword.toLowerCase();
                matches = auction.getTitle().toLowerCase().contains(searchTerm) ||
                        (auction.getDescription() != null &&
                                auction.getDescription().toLowerCase().contains(searchTerm));
            }

            // Category filter
            if (matches && category != null && !category.trim().isEmpty()) {
                matches = category.equalsIgnoreCase(auction.getCategory());
            }

            // Price range filter
            if (matches && minPrice != null) {
                matches = auction.getCurrentPrice() >= minPrice;
            }

            if (matches && maxPrice != null) {
                matches = auction.getCurrentPrice() <= maxPrice;
            }

            if (matches) {
                results.add(auction);
            }
        }

        LOGGER.info("Search found " + results.size() + " auctions");
        return results;
    }

    /**
     * Check if auction has ended
     */
    public boolean hasAuctionEnded(Long id) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            Auction auction = getAuctionById(id);
            return java.time.LocalDateTime.now().isAfter(auction.getEndTime());
        } catch (RemoteException e) {
            LOGGER.severe("Error checking if auction has ended: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Get auctions ending soon (within the next 24 hours)
     */
    public List<Auction> getAuctionsEndingSoon() throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }

        List<Auction> endingSoon = new ArrayList<>();
        List<Auction> activeAuctions = findActiveAuctions();
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        java.time.LocalDateTime tomorrow = now.plusHours(24);

        for (Auction auction : activeAuctions) {
            if (auction.getEndTime().isBefore(tomorrow) &&
                    auction.getEndTime().isAfter(now)) {
                endingSoon.add(auction);
            }
        }

        LOGGER.info("Found " + endingSoon.size() + " auctions ending soon");
        return endingSoon;
    }

    /**
     * Get auctions with no winner (ended but not assigned)
     */
    public List<Auction> getAuctionsWithoutWinner() throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }

        List<Auction> withoutWinner = new ArrayList<>();
        List<Auction> allAuctions = findAll();
        java.time.LocalDateTime now = java.time.LocalDateTime.now();

        for (Auction auction : allAuctions) {
            if (auction.getEndTime().isBefore(now) &&
                    auction.getWinnerId() == null) {
                withoutWinner.add(auction);
            }
        }

        LOGGER.info("Found " + withoutWinner.size() + " auctions without winner");
        return withoutWinner;
    }

    /**
     * Get total count of active auctions
     */
    public int getActiveAuctionsCount() throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }
        try {
            List<Auction> activeAuctions = findActiveAuctions();
            int count = activeAuctions.size();
            LOGGER.info("Active auctions count: " + count);
            return count;
        } catch (RemoteException e) {
            LOGGER.severe("Error getting active auctions count: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Get auctions by user (created by)
     * Note: This assumes there's a way to identify who created the auction
     * You might need to add a 'created_by' field to your Auction entity
     */
    public List<Auction> getAuctionsByUser(Long userId) throws RemoteException {
        if (auctionService == null) {
            throw new RemoteException("AuctionService is not available. Please start the auction-server.");
        }

        // Since your Auction entity doesn't have created_by field,
        // this is a placeholder implementation
        // You should implement proper filtering based on your actual data structure
        LOGGER.warning("getAuctionsByUser() not fully implemented - requires created_by field in Auction entity");
        return new ArrayList<>();
    }

    /**
     * Validate auction before creation/update
     */
    public void validateAuction(Auction auction) throws RemoteException {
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

        if (auction.getStartTime().isBefore(java.time.LocalDateTime.now())) {
            throw new RemoteException("Start time cannot be in the past");
        }

        LOGGER.info("Auction validation passed: " + auction.getTitle());
    }
}