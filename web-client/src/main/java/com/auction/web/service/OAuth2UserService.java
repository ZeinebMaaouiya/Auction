package com.auction.web.service;

import com.auction.commons.models.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;

@Service
public class OAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private AuthFacade authFacade;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        System.out.println("OAuth2: Loading user for provider: " + registrationId);
        
        OAuth2User oauth2User;
        try {
            oauth2User = super.loadUser(userRequest);
        } catch (OAuth2AuthenticationException e) {
            System.err.println("OAuth2 Error in loadUser:");
            System.err.println("  Provider: " + registrationId);
            System.err.println("  Error: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("  Cause: " + e.getCause().getMessage());
                e.getCause().printStackTrace();
            }
            throw e;
        }
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        // Extract user information based on provider
        String email = null;
        String firstName = null;
        String lastName = null;
        String name = null;
        
        if ("google".equals(registrationId)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            if (name != null) {
                String[] nameParts = name.split(" ", 2);
                firstName = nameParts[0];
                lastName = nameParts.length > 1 ? nameParts[1] : "";
            }
        } else if ("github".equals(registrationId)) {
            email = (String) attributes.get("email");
            name = (String) attributes.get("name");
            if (name != null) {
                String[] nameParts = name.split(" ", 2);
                firstName = nameParts[0];
                lastName = nameParts.length > 1 ? nameParts[1] : "";
            } else {
                // Fallback to login if name not available
                String login = (String) attributes.get("login");
                firstName = login != null ? login : "User";
                lastName = "";
            }
        }
        
        // Create or get user from database via RMI
        if (email != null) {
            try {
                User user = authFacade.getUserByEmail(email);
                if (user == null) {
                    // Create new user via OAuth
                    user = new User();
                    user.setEmail(email);
                    user.setName(firstName != null ? firstName : "OAuth" + " " + lastName != null ? lastName : "User");
                    user.setRole("bidder");
                    // For OAuth users, set a random password hash (they won't use it)
                    // The auth service will hash it
                    user.setPassword("OAUTH_" + System.currentTimeMillis());
                    // Register via RMI
                    boolean registered = authFacade.register(user);
                    if (registered) {
                        // Get the created user
                        user = authFacade.getUserByEmail(email);
                    }
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

        }
        
        Collection<? extends GrantedAuthority> authorities = Collections.singletonList(
            new SimpleGrantedAuthority("ROLE_USER")
        );
        
        return new CustomOAuth2User(oauth2User, authorities);
    }
    
    // Custom OAuth2User implementation
    private static class CustomOAuth2User implements OAuth2User {
        private final OAuth2User oauth2User;
        private final Collection<? extends GrantedAuthority> authorities;
        
        public CustomOAuth2User(OAuth2User oauth2User, Collection<? extends GrantedAuthority> authorities) {
            this.oauth2User = oauth2User;
            this.authorities = authorities;
        }
        
        @Override
        public Map<String, Object> getAttributes() {
            return oauth2User.getAttributes();
        }
        
        @Override
        public Collection<? extends GrantedAuthority> getAuthorities() {
            return authorities;
        }
        
        @Override
        public String getName() {
            return oauth2User.getName();
        }
    }
}

