package com.auction.commons.interfaces;

import com.auction.commons.models.Auction;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Optional;

public interface AuctionService extends Remote {

    // Basic CRUD
    Auction create(Auction auction) throws RemoteException;

    Auction findById(Long id) throws RemoteException;

    List<Auction> findAll() throws RemoteException;

    Auction update(Long id, Auction auction) throws RemoteException;

    void delete(Long id) throws RemoteException;

    void softDelete(Long id) throws RemoteException;

    // Essential finders
    List<Auction> findByCategory(String category) throws RemoteException;

    List<Auction> findActiveAuctions() throws RemoteException;

    // Essential business logic
    boolean placeBid(Long auctionId, Double bidAmount, Long bidderId) throws RemoteException;

    void setWinner(Long auctionId, Long winnerId) throws RemoteException;

    boolean isAuctionActive(Long id) throws RemoteException;
}