package com.auction.auth;

import com.auction.commons.interfaces.AuthService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class AuthServer {

    public static final int PORT = 2001;
    public static final String SERVICE_NAME = "AuthService";

    public static void main(String[] args) {
        try {
            // Set RMI hostname to localhost to ensure clients connect correctly
            System.setProperty("java.rmi.server.hostname", "localhost");
            
            // try to create registry; if exists, get it
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(PORT);
                System.out.println("RMI registry created on port " + PORT);
            } catch (Exception e) {
                System.out.println("RMI registry already exists, getting registry...");
                registry = LocateRegistry.getRegistry(PORT);
            }

            AuthService auth = new AuthServiceImpl();
            registry.rebind(SERVICE_NAME, auth);
            System.out.println("AuthService bound as '" + SERVICE_NAME + "' on port " + PORT);
            System.out.println("Auth server is ready.");
            
            // Keep server running
            System.out.println("Auth server is running. Press Ctrl+C to stop.");
            Object keepAlive = new Object();
            synchronized (keepAlive) {
                try {
                    keepAlive.wait(); // Keep server running indefinitely
                } catch (InterruptedException e) {
                    System.out.println("Server interrupted, shutting down...");
                }
            }
        } catch (Exception ex) {
            System.err.println("AuthServer exception:");
            ex.printStackTrace();
        }
    }
}

