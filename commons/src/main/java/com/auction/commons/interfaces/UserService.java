package com.auction.commons.interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import com.auction.commons.models.User;
import com.auction.commons.models.Wallet;
import com.auction.commons.models.WalletTransaction;

public interface UserService extends Remote {
    List<User> listUsers() throws RemoteException;
    User getUserById(int id) throws RemoteException;
    User createUser(User user) throws RemoteException;
    User updateUser(User user) throws RemoteException;
    boolean deleteUser(int id) throws RemoteException;

    Wallet getWalletByUserId(Long userId) throws RemoteException;
    List<WalletTransaction> getTransactions() throws RemoteException;
    List<WalletTransaction> getWalletTransactions(Long walletId) throws RemoteException;
    List<WalletTransaction> getWalletTransactions(Long walletId, int limit) throws RemoteException;
    WalletTransaction createTransaction(Long walletId, Float amount, String type, String comment) throws RemoteException;
    Wallet fundWallet(Long userId, Float amount, String comment) throws RemoteException;
    Wallet withdrawFromWallet(Long userId, Float amount, String comment) throws RemoteException;
    Wallet holdBalanceForBid(Long userId, Float amount, Long auctionId) throws RemoteException;
    Wallet releaseHeldBalance(Long userId, Float amount, Long auctionId) throws RemoteException;
    Float getAvailableBalance(Long userId) throws RemoteException;
    Float getHeldBalance(Long userId) throws RemoteException;
}
