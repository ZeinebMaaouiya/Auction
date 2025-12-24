package com.auction.web.config;

import com.auction.web.controller.OAuth2SuccessHandler;
import com.auction.web.service.OAuth2UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private OAuth2UserService oAuth2UserService;
    
    @Autowired
    private OAuth2SuccessHandler oAuth2SuccessHandler;
    
    @Autowired
    private com.auction.web.controller.OAuth2FailureHandler oAuth2FailureHandler;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Add session authentication filter before other filters
            .addFilterBefore(new SessionAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
            
            .authorizeHttpRequests(auth -> auth
                // Public pages - allow everyone
                .requestMatchers("/login", "/register", "/reset-password").permitAll()
                .requestMatchers("/login/**", "/register/**", "/reset-password/**").permitAll()
                
                // Static resources - allow everyone
                .requestMatchers("/styles/**", "/assets/**", "/js/**", "/static/**", "/css/**", "/images/**").permitAll()
                
                // Public pages
                .requestMatchers("/", "/marketplace", "/marketplace/**", "/about", "/contact", "/contact/**", "/auctions", "/auctions/**").permitAll()
                
                // OAuth2 callback endpoints
                .requestMatchers("/login/oauth2/**", "/oauth2/**").permitAll()
                
                // Dashboard routes - ADMIN ONLY
                .requestMatchers("/dashboard/**").permitAll() //.hasRole("ADMIN")
                
                // Profile routes - require authentication
                .requestMatchers("/profile/**").hasAnyRole("ADMIN", "USER", "BIDDER")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            );
        
        // Always configure OAuth2 - it will handle missing credentials gracefully
        // The OAuth buttons will be conditionally shown in templates based on configuration
        http.oauth2Login(oauth2 -> oauth2
            .loginPage("/login")
            .userInfoEndpoint(userInfo -> userInfo
                .userService(oAuth2UserService)
            )
            .successHandler(oAuth2SuccessHandler)
            .failureHandler(oAuth2FailureHandler)
        );
        
        
        
        http
            // Custom access denied handler
            .exceptionHandling(exceptions -> exceptions
                .accessDeniedHandler(accessDeniedHandler())
            )
            // Session management
            .sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
            )
            .csrf(csrf -> csrf.disable());

        return http.build();
    }
    
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("user") != null) {
                // User is logged in but doesn't have permission
                response.sendRedirect("/profile?error=access_denied");
            } else {
                // User is not logged in
                response.sendRedirect("/login?error=login_required");
            }
        };
    }
}
