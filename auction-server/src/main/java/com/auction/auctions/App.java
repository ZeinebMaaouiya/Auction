package com.auction.auctions;

import com.auction.commons.interfaces.AuctionService;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Hello world!
 *
 */
public class App 
{

    public static final int PORT = 1015;
    public static final String SERVICE_NAME = "AuctionService";

    public static void main( String[] args )
    {

        try {
            // Try to create registry; if exists, get it
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(PORT);
                System.out.println("✓ RMI registry created on port " + PORT);
            } catch (Exception e) {
                System.out.println("✓ RMI registry already exists, getting registry...");
                registry = LocateRegistry.getRegistry(PORT);
            }

            AuctionService auctionService = new AuctionServiceImpl();
            registry.rebind(SERVICE_NAME, auctionService);

            System.out.println("✓ AuctionService bound as '" + SERVICE_NAME + "' on port " + PORT);
            System.out.println("✓ Auction server is ready.");
            System.out.println("✓ Service details:");
            System.out.println("    Host: localhost");
            System.out.println("    Port: " + PORT);
            System.out.println("    Service: " + SERVICE_NAME);

            // Keep server running
            System.out.println("\n=== Auction Server Running ===");
            System.out.println("Press Ctrl+C to stop the server");

            Object keepAlive = new Object();
            synchronized (keepAlive) {
                try {
                    keepAlive.wait(); // Keep server running indefinitely
                } catch (InterruptedException e) {
                    System.out.println("Server interrupted, shutting down...");
                }
            }
        } catch (Exception ex) {
            System.err.println("✗ AuctionServer exception:");
            ex.printStackTrace();
            System.exit(1);
        }
    }

}
