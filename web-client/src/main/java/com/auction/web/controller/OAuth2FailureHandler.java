package com.auction.web.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2FailureHandler implements AuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
            AuthenticationException exception) throws IOException, ServletException {
        
        // Log the error details
        System.err.println("OAuth2 Authentication Failed:");
        System.err.println("Error: " + exception.getMessage());
        System.err.println("Exception Type: " + exception.getClass().getName());
        if (exception.getCause() != null) {
            System.err.println("Cause: " + exception.getCause().getMessage());
        }
        
        // Log request details
        System.err.println("Request URI: " + request.getRequestURI());
        System.err.println("Query String: " + request.getQueryString());
        
        // Redirect to login with error message
        String errorMessage = "oauth_error";
        if (exception.getMessage() != null) {
            if (exception.getMessage().contains("401")) {
                errorMessage = "oauth_401_invalid_credentials";
            } else if (exception.getMessage().contains("redirect_uri")) {
                errorMessage = "oauth_redirect_uri_mismatch";
            }
        }
        
        response.sendRedirect("/login?error=" + errorMessage);
    }
}





