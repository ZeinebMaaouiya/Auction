package com.auction.web.controller;

import com.auction.commons.models.User;
import com.auction.web.service.AuthServiceClient;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;

@Component
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private AuthServiceClient authServiceClient;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {
        
        OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        String email = null;
        if (attributes.containsKey("email")) {
            email = (String) attributes.get("email");
        } else if (attributes.containsKey("login")) {
            // GitHub might use login, try to get email from user info
            email = (String) attributes.get("login") + "@github.local";
        }
        
        if (email != null) {
            // Get user from database via RMI
            User user = authServiceClient.getUserByEmail(email);
            if (user != null) {
                // Store user in session
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getId());
                session.setAttribute("userEmail", user.getEmail());
                session.setAttribute("userRole", user.getRole());
                
                // Redirect based on user role
                String role = user.getRole();
                if (role != null && (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("admin"))) {
                    getRedirectStrategy().sendRedirect(request, response, "/dashboard");
                    return;
                } else {
                    // For BIDDER, USER, or any other role, redirect to profile
                    getRedirectStrategy().sendRedirect(request, response, "/profile");
                    return;
                }
            }
        }
        
        // Default redirect if user not found
        super.onAuthenticationSuccess(request, response, authentication);
    }
}

