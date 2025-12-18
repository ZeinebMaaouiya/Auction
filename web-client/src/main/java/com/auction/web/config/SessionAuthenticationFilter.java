package com.auction.web.config;

import com.auction.commons.models.User;
import com.auction.web.util.RoleUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Custom filter to check for session-based authentication
 * and create Spring Security Authentication if user is in session
 */
public class SessionAuthenticationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String uri = request.getRequestURI();
        if (uri.startsWith("/login") || uri.startsWith("/signin") || uri.startsWith("/register") || uri.startsWith("/reset-password")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        HttpSession session = request.getSession(false);
        
        // Check if user is already authenticated by Spring Security
        Authentication existingAuth = SecurityContextHolder.getContext().getAuthentication();
        
        // If not authenticated and session has user, create authentication
        if ((existingAuth == null || !existingAuth.isAuthenticated()) && session != null) {
            User user = (User) session.getAttribute("user");
            
            if (user != null) {
                // Create authorities based on user role
                Collection<GrantedAuthority> authorities = new ArrayList<>();
                if (RoleUtils.isAdmin(user)) {
                    authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                } else {
                    authorities.add(new SimpleGrantedAuthority("ROLE_USER"));
                }
                
                // Create authentication token
                UsernamePasswordAuthenticationToken authentication = 
                    new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
                authentication.setDetails(user);
                
                // Set authentication in security context
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}


