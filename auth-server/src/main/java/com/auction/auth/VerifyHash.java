package com.auction.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class VerifyHash {
    public static void main(String[] args) {
        String hash = "$2a$10$5Twp1VZ.TVsrawpVpfz/6uZw7fGRDR0rV9eKF/aMF1JWAXEYJ07si";
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        System.out.println("Checking '123': " + encoder.matches("123", hash));
        System.out.println("Checking '1234': " + encoder.matches("1234", hash));
    }
}
