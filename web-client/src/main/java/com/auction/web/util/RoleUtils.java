package com.auction.web.util;

import com.auction.commons.models.User;

/**
 * Utility class for role-based operations
 */
public class RoleUtils {

    /**
     * Check if a user has the ADMIN role (case-insensitive)
     * @param user The user to check
     * @return true if user is an admin, false otherwise
     */
    public static boolean isAdmin(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        return "ADMIN".equalsIgnoreCase(user.getRole());
    }

    /**
     * Check if a role string represents an ADMIN role (case-insensitive)
     * @param role The role string to check
     * @return true if role is ADMIN, false otherwise
     */
    public static boolean isAdmin(String role) {
        if (role == null || role.trim().isEmpty()) {
            return false;
        }
        return "ADMIN".equalsIgnoreCase(role.trim());
    }
}



