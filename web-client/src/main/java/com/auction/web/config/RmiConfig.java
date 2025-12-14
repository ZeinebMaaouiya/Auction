package com.auction.web.config;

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

    @Value("${rmi.user.port:1100}")
    private int userPort;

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
}
