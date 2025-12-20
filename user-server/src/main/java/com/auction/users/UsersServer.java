package com.auction.users;

import com.auction.commons.interfaces.UserService;
import org.springframework.context.annotation.ComponentScan;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

@ComponentScan(basePackages = {"com.auction.user", "com.auction.commons"})
public class UsersServer {

    private static final int RMI_PORT = 1100;
    private static final String SERVICE_NAME = "UserService";

    public static void main(String[] args) {
        try {
            // Create RMI Registry on port 1100
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("✓ RMI Registry created on port " + RMI_PORT);

            // Create service implementation
            UserService userService = new UserServiceImpl();

            // Bind service to registry
            registry.rebind(SERVICE_NAME, userService);

            System.out.println("✓ UserService registered and ready for remote calls");
            System.out.println("✓ User Server started successfully on port " + RMI_PORT);

            // Keep server running
            System.out.println("User server is running. Press Ctrl+C to stop.");
            Object keepAlive = new Object();
            synchronized (keepAlive) {
                try {
                    keepAlive.wait(); // Keep server running indefinitely
                } catch (InterruptedException e) {
                    System.out.println("Server interrupted, shutting down...");
                }
            }

        } catch (RemoteException e) {
            System.out.println("✗ Failed to start User Server: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}