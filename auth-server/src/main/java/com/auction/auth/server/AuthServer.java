package com.auction.auth.server;

import com.auction.auth.impl.AuthServiceImpl;
import com.auction.commons.interfaces.AuthService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class AuthServer {

    public static final int PORT = 2001;
    public static final String SERVICE_NAME = "AuthService";

    public static void main(String[] args) {
        // #region agent log
        try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
            fw.write("{\"location\":\"AuthServer.java:16\",\"message\":\"AuthServer starting\",\"data\":{\"port\":\"" + PORT + "\",\"serviceName\":\"" + SERVICE_NAME + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"STARTUP\"}\n");
        } catch (Exception e) {}
        // #endregion
        try {
            // try to create registry; if exists, get it
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(PORT);
                System.out.println("RMI registry created on port " + PORT);
                // #region agent log
                try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                    fw.write("{\"location\":\"AuthServer.java:23\",\"message\":\"RMI registry created\",\"data\":{\"port\":\"" + PORT + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"STARTUP\"}\n");
                } catch (Exception e) {}
                // #endregion
            } catch (Exception e) {
                System.out.println("RMI registry already exists, getting registry...");
                registry = LocateRegistry.getRegistry(PORT);
                // #region agent log
                try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                    fw.write("{\"location\":\"AuthServer.java:29\",\"message\":\"RMI registry retrieved\",\"data\":{\"port\":\"" + PORT + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"STARTUP\"}\n");
                } catch (Exception e2) {}
                // #endregion
            }

            AuthService auth = new AuthServiceImpl();
            // #region agent log
            try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                fw.write("{\"location\":\"AuthServer.java:35\",\"message\":\"AuthServiceImpl created\",\"data\":{\"serviceClass\":\"" + auth.getClass().getName() + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"STARTUP\"}\n");
            } catch (Exception e) {}
            // #endregion
            registry.rebind(SERVICE_NAME, auth);
            System.out.println("AuthService bound as '" + SERVICE_NAME + "' on port " + PORT);
            System.out.println("Auth server is ready.");
            // #region agent log
            try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                fw.write("{\"location\":\"AuthServer.java:40\",\"message\":\"AuthService bound successfully\",\"data\":{\"serviceName\":\"" + SERVICE_NAME + "\",\"port\":\"" + PORT + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"STARTUP\"}\n");
            } catch (Exception e) {}
            // #endregion
            
            // Keep server running
            System.out.println("Auth server is running. Press Ctrl+C to stop.");
            // #region agent log
            try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                fw.write("{\"location\":\"AuthServer.java:47\",\"message\":\"Server entering keep-alive loop\",\"data\":{},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"STARTUP\"}\n");
            } catch (Exception e) {}
            // #endregion
            Object keepAlive = new Object();
            synchronized (keepAlive) {
                try {
                    keepAlive.wait(); // Keep server running indefinitely
                } catch (InterruptedException e) {
                    System.out.println("Server interrupted, shutting down...");
                    // #region agent log
                    try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                        fw.write("{\"location\":\"AuthServer.java:55\",\"message\":\"Server interrupted, shutting down\",\"data\":{},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"SHUTDOWN\"}\n");
                    } catch (Exception ex) {}
                    // #endregion
                }
            }
        } catch (Exception ex) {
            System.err.println("AuthServer exception:");
            ex.printStackTrace();
            // #region agent log
            try (java.io.FileWriter fw = new java.io.FileWriter("/Users/zeinebmaaouiya/git/Auction/.cursor/debug.log", true)) {
                fw.write("{\"location\":\"AuthServer.java:46\",\"message\":\"AuthServer startup error\",\"data\":{\"error\":\"" + ex.getMessage().replace("\"", "\\\"") + "\",\"errorType\":\"" + ex.getClass().getName() + "\"},\"timestamp\":" + System.currentTimeMillis() + ",\"sessionId\":\"debug-session\",\"runId\":\"run1\",\"hypothesisId\":\"STARTUP\"}\n");
            } catch (Exception e) {}
            // #endregion
        }
    }
}

