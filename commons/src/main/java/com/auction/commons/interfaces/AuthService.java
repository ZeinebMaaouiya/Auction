package com.auction.commons.interfaces;
import com.auction.commons.models.User;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AuthService extends Remote {

    /**
     * Register a user. Returns true if created, false if email already exists.
     */
    boolean register(User user) throws RemoteException;

    /**
     * Login: returns the User (without password) if credentials valid, otherwise null.
     */
    User login(String email, String password) throws RemoteException;

    /**
     * Request password reset (sends email in real life). Here returns true if email exists.
     */
    boolean requestPasswordReset(String email) throws RemoteException;

    /**
     * Fetch user by email (for internal use, or client can use).
     */
    User getUserByEmail(String email) throws RemoteException;

    /**
     * Update password for a user by email. Returns true if updated successfully.
     */
    boolean updatePassword(String email, String newPassword) throws RemoteException;
}




