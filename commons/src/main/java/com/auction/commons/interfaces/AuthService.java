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
     * Request password reset. Returns the reset token if email exists, null otherwise.
     * The token should be sent to the user via email.
     */
    String requestPasswordReset(String email) throws RemoteException;

    /**
     * Reset password using a token. Returns true if successful, false if token is invalid or expired.
     */
    boolean resetPassword(String token, String newPassword) throws RemoteException;

    /**
     * Fetch user by email (for internal use, or client can use).
     */
    User getUserByEmail(String email) throws RemoteException;

    /**
     * Update password for a user by email. Returns true if updated successfully.
     */
    boolean updatePassword(String email, String newPassword) throws RemoteException;
}




