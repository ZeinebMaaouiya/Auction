package com.auction.web.service;

import com.auction.commons.interfaces.UserService;
import com.auction.commons.models.User;
import com.auction.commons.models.Wallet;
import com.auction.commons.models.WalletTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.rmi.RemoteException;
import java.util.List;
import java.util.logging.Logger;

@Service
public class UserFacade {

    private static final Logger LOGGER = Logger.getLogger(UserFacade.class.getName());

    @Autowired(required = false)
    private UserService userService;

    public List<User> listUsers() throws RemoteException {
        if (userService == null) {
            throw new RemoteException("UserService is not available. Please start the user-server.");
        }
        try {
            LOGGER.info("Fetching all users from User Server");
            return userService.listUsers();
        } catch (RemoteException e) {
            LOGGER.severe("Error listing users: " + e.getMessage());
            throw e;
        }
    }

    public User getUserById(int id) throws RemoteException {
        if (userService == null) {
            throw new RemoteException("UserService is not available. Please start the user-server.");
        }
        try {
            LOGGER.info("Fetching user with id: " + id);
            return userService.getUserById(id);
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching user: " + e.getMessage());
            throw e;
        }
    }

    public User createUser(User user) throws RemoteException {
        try {
            LOGGER.info("Creating new user: " + user.getEmail());
            return userService.createUser(user);
        } catch (RemoteException e) {
            LOGGER.severe("Error creating user: " + e.getMessage());
            throw e;
        }
    }

    public User updateUser(User user) throws RemoteException {
        try {
            LOGGER.info("Updating user with id: " + user.getId());
            return userService.updateUser(user);
        } catch (RemoteException e) {
            LOGGER.severe("Error updating user: " + e.getMessage());
            throw e;
        }
    }

    public boolean deleteUser(int id) throws RemoteException {
        try {
            LOGGER.info("Deleting user with id: " + id);
            return userService.deleteUser(id);
        } catch (RemoteException e) {
            LOGGER.severe("Error deleting user: " + e.getMessage());
            throw e;
        }
    }

    // ---- Wallet methods ----
    public Wallet getWalletByUserId(Long userId) throws RemoteException {
        try {
            LOGGER.info("Fetching wallet for user: " + userId);
            return userService.getWalletByUserId(userId);
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching wallet: " + e.getMessage());
            throw e;
        }
    }

    public List<WalletTransaction> getTransactions() throws RemoteException {
        try {
            LOGGER.info("Fetching all wallet transactions");
            return userService.getTransactions();
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching transactions: " + e.getMessage());
            throw e;
        }
    }

    public List<WalletTransaction> getWalletTransactions(Long walletId) throws RemoteException {
        try {
            LOGGER.info("Fetching transactions for wallet: " + walletId);
            return userService.getWalletTransactions(walletId);
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching wallet transactions: " + e.getMessage());
            throw e;
        }
    }

    public List<WalletTransaction> getWalletTransactions(Long walletId, int limit) throws RemoteException {
        try {
            LOGGER.info("Fetching last " + limit + " transactions for wallet: " + walletId);
            return userService.getWalletTransactions(walletId, limit);
        } catch (RemoteException e) {
            LOGGER.severe("Error fetching wallet transactions: " + e.getMessage());
            throw e;
        }
    }

    public Wallet fundWallet(Long userId, Float amount, String comment) throws RemoteException {
        try {
            LOGGER.info("Funding wallet for user: " + userId);
            return userService.fundWallet(userId, amount, comment);
        } catch (RemoteException e) {
            LOGGER.severe("Error funding wallet: " + e.getMessage());
            throw e;
        }
    }

    public Wallet withdrawFromWallet(Long userId, Float amount, String comment) throws RemoteException {
        try {
            LOGGER.info("Withdrawing from wallet for user: " + userId);
            return userService.withdrawFromWallet(userId, amount, comment);
        } catch (RemoteException e) {
            LOGGER.severe("Error withdrawing wallet: " + e.getMessage());
            throw e;
        }
    }

    public Wallet holdBalanceForBid(Long userId, Float amount, Long auctionId) throws RemoteException {
        try {
            LOGGER.info("Holding balance for a bid: " + userId);
            return userService.holdBalanceForBid(userId, amount, auctionId);
        } catch (RemoteException e) {
            LOGGER.severe("Error holding balance for a bid: " + e.getMessage());
            throw e;
        }
    }

    public Wallet releaseHeldBalance(Long userId, Float amount, Long auctionId) throws RemoteException {
        try {
            LOGGER.info("Releasing held balance for user: " + userId);
            return userService.releaseHeldBalance(userId, amount, auctionId);
        } catch (RemoteException e) {
            LOGGER.severe("Error releasing held balance: " + e.getMessage());
            throw e;
        }
    }

    public Float getAvailableBalance(Long userId) throws RemoteException {
        try {
            return userService.getAvailableBalance(userId);
        } catch (RemoteException e) {
            LOGGER.severe("Error getting available balance: " + e.getMessage());
            throw e;
        }
    }

    public Float getHeldBalance(Long userId) throws RemoteException {
        try {
            return userService.getHeldBalance(userId);
        } catch (RemoteException e) {
            LOGGER.severe("Error getting held balance: " + e.getMessage());
            throw e;
        }
    }
}
