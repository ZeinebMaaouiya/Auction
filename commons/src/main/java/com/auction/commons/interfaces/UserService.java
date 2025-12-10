package com.auction.commons.interfaces;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import com.auction.commons.models.User;

public interface UserService extends Remote {
    List<User> listUsers() throws RemoteException;
    User getUserById(int id) throws RemoteException;
    User createUser(User user) throws RemoteException;
    User updateUser(User user) throws RemoteException;
    boolean deleteUser(int id) throws RemoteException;
}
