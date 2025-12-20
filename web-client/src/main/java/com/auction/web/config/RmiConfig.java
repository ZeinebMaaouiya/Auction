package com.auction.web.config;

import com.auction.commons.interfaces.AuctionService;
import com.auction.commons.interfaces.AuthService;
import com.auction.commons.interfaces.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.logging.Logger;

@Configuration
public class RmiConfig {

    private static final Logger LOGGER = Logger.getLogger(RmiConfig.class.getName());

    @Value("${rmi.user.host:localhost}")
    private String userHost;

    @Value("${rmi.auth.host:localhost}")
    private String authHost;

    @Value("${rmi.auction.host:localhost}")
    private String auctionHost;

    @Value("${rmi.user.port:1100}")
    private int userPort;

    @Value("${rmi.auth.port:2001}")
    private int authPort;

    @Value("${rmi.auction.port:1015}")
    private int auctionPort;

    @Bean
    public UserService userService() {
        try {
            Registry registry = LocateRegistry.getRegistry(userHost, userPort);
            UserService service = (UserService) registry.lookup("UserService");
            LOGGER.info("✓ Connected to UserService at " + userHost + ":" + userPort);
            return service;
        } catch (RemoteException | NotBoundException e) {
            LOGGER.warning("⚠ Failed to connect to UserService at " + userHost + ":" + userPort + " - " + e.getMessage());
            LOGGER.warning("⚠ Web-client will start but UserService features will be unavailable. Start user-server to enable.");
            // Return null - UserFacade will need to handle null checks
            return null;
        }
    }

    @Bean
    public AuthService authService() {
        try {
            Registry registry = LocateRegistry.getRegistry(authHost, authPort);
            AuthService service = (AuthService) registry.lookup("AuthService");
            LOGGER.info("✓ Connected to AuthService at " + authHost + ":" + authPort);
            return service;
        } catch (RemoteException | NotBoundException e) {
            LOGGER.warning("⚠ Failed to connect to AuthService at " + authHost + ":" + authPort + " - " + e.getMessage());
            LOGGER.warning("⚠ Web-client will start but AuthService features will be unavailable. Start auth-server to enable.");
            // Return null - AuthFacade will need to handle null checks
            return null;
        }
    }

    @Bean
    public AuctionService auctionService() {
        try {
            Registry registry = LocateRegistry.getRegistry(auctionHost, auctionPort);
            AuctionService service = (AuctionService) registry.lookup("AuctionService");
            LOGGER.info("✓ Connected to AuctionService at " + auctionHost + ":" + auctionPort);
            return service;
        } catch (RemoteException | NotBoundException e) {
            LOGGER.warning("⚠ Failed to connect to AuctionService at " + auctionHost + ":" + auctionPort + " - " + e.getMessage());
            LOGGER.warning("⚠ Web-client will start but AuctionService features will be unavailable. Start auth-server to enable.");
            // Return null - AuctionFacade will need to handle null checks
            return null;
        }
    }
}
