package com.auction.web.service;

import com.auction.commons.interfaces.AuthService;
import com.auction.commons.models.User;
import org.springframework.stereotype.Service;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

@Service
public class AuthServiceClient {

    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 2001;
    private static final String SERVICE_NAME = "AuthService";

    @jakarta.annotation.PostConstruct
    public void init() {
        // Test connection on startup (non-blocking)
        try {
            getAuthService();
        } catch (Exception e) {
            System.err.println("WARNING: Could not connect to AuthService on startup. Make sure auth-server is running.");
        }
    }

    private AuthService getAuthService() throws RemoteException, NotBoundException {
        Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
        return (AuthService) registry.lookup(SERVICE_NAME);
    }

    public User login(String email, String password) {
        try {
            AuthService authService = getAuthService();
            return authService.login(email, password);
        } catch (java.rmi.ConnectException e) {
            e.printStackTrace();
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean register(User user) {
        try {
            AuthService authService = getAuthService();
            return authService.register(user);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public User getUserByEmail(String email) {
        try {
            AuthService authService = getAuthService();
            return authService.getUserByEmail(email);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean requestPasswordReset(String email) {
        try {
            AuthService authService = getAuthService();
            return authService.requestPasswordReset(email);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}

