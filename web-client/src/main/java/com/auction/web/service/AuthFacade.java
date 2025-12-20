package com.auction.web.service;

import com.auction.commons.interfaces.AuthService;
import com.auction.commons.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.rmi.RemoteException;
import java.util.logging.Logger;

@Service
public class AuthFacade {
    private static final Logger LOGGER = Logger.getLogger(UserFacade.class.getName());

    @Autowired(required = false)
    private AuthService authService;

    public User login(String email, String password) throws RemoteException {
        if (authService == null) {
            throw new RemoteException("AuthService is not available. Please start the auth-server.");
        }
        try {
            LOGGER.info("Login...");
            return authService.login(email, password);
        } catch (RemoteException e) {
            LOGGER.severe("Error listing authentication: " + e.getMessage());
            throw e;
        }
    }

    public boolean register(User user) throws RemoteException {
        if (authService == null) {
            throw new RemoteException("AuthService is not available. Please start the auth-server.");
        }
        try {
            LOGGER.info("Register...");
            return authService.register(user);
        } catch (Exception e) {
            LOGGER.severe("Error listing authentication: " + e.getMessage());
            throw e;
        }
    }

    public User getUserByEmail(String email) throws RemoteException {
        if (authService == null) {
            throw new RemoteException("AuthService is not available. Please start the auth-server.");
        }
        try {
            LOGGER.info("Getting user by email...");
            return authService.getUserByEmail(email);
        } catch (Exception e) {
            LOGGER.severe("Error listing authentication: " + e.getMessage());
            throw e;
        }
    }

    public String requestPasswordReset(String email) throws RemoteException {
        if (authService == null) {
            throw new RemoteException("AuthService is not available. Please start the auth-server.");
        }
        try {
            LOGGER.info("Requesting password reset...");
            return authService.requestPasswordReset(email);
        } catch (Exception e) {
            LOGGER.severe("Error listing authentication: " + e.getMessage());
            throw e;
        }
    }

    public boolean resetPassword(String token, String newPassword) throws RemoteException {
        if (authService == null) {
            throw new RemoteException("AuthService is not available. Please start the auth-server.");
        }
        try {
            LOGGER.info("Resetting password with token...");
            return authService.resetPassword(token, newPassword);
        } catch (Exception e) {
            LOGGER.severe("Error resetting password: " + e.getMessage());
            throw e;
        }
    }

}
