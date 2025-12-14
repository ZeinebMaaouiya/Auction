package com.auction.web.controller.Dashboard;

import com.auction.commons.models.User;
import com.auction.web.service.UserFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Controller
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger LOGGER = Logger.getLogger(UserController.class.getName());

    @Autowired
    private UserFacade userFacade;

    // ===== MVC endpoints for dashboard pages =====
    @GetMapping("/dashboard/users")
    public String listPage(Model model) {
        try {
            model.addAttribute("users", userFacade.listUsers());
        } catch (RemoteException e) {
            LOGGER.severe("Failed to list users: " + e.getMessage());
            model.addAttribute("users", null);
            model.addAttribute("error", "Failed to load users: " + e.getMessage());
        }
        return "dashboard/users";
    }

    @GetMapping("/dashboard/users/add")
    public String addForm() {
        return "dashboard/add_user";
    }

    @PostMapping("/dashboard/users")
    public String create(@RequestParam String name,
                         @RequestParam String email,
                         @RequestParam String password,
                         @RequestParam(defaultValue = "bidder") String role,
                         @RequestParam(defaultValue = "active") String status,
                         @RequestParam(name = "phone_number", required = false) String phoneNumber,
                         RedirectAttributes redirectAttributes) {
        User user = new User();
        // Split name into firstName and lastName
        String[] nameParts = name.split(" ", 2);
        user.setFirstName(nameParts[0]);
        user.setLastName(nameParts.length > 1 ? nameParts[1] : "");
        user.setEmail(email);
        user.setPasswordHash(password); // Will be hashed by the service
        user.setRole(role);
        user.setPhone(phoneNumber);
        user.setCreatedAt(LocalDateTime.now());

        try {
            userFacade.createUser(user);
            redirectAttributes.addFlashAttribute("success", "User created successfully.");
        } catch (RemoteException e) {
            LOGGER.severe("Failed to create user: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to create user: " + e.getMessage());
        }
        return "redirect:/dashboard/users";
    }

    @GetMapping("/dashboard/users/{id}")
    public String view(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        try {
            User user = userFacade.getUserById(id);
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "User not found.");
                return "redirect:/dashboard/users";
            }
            model.addAttribute("user", user);
            return "dashboard/user_profile";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to load user: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to load user: " + e.getMessage());
            return "redirect:/dashboard/users";
        }
    }

    @GetMapping("/dashboard/users/edit/{id}")
    public String editForm(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        try {
            User user = userFacade.getUserById(id);
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "User not found.");
                return "redirect:/dashboard/users";
            }
            model.addAttribute("user", user);
            return "dashboard/edit_user";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to load user: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to load user: " + e.getMessage());
            return "redirect:/dashboard/users";
        }
    }

    @PostMapping("/dashboard/users/update")
    public String update(@RequestParam Long id,
                         @RequestParam String name,
                         @RequestParam String email,
                         @RequestParam(required = false) String password,
                         @RequestParam(defaultValue = "bidder") String role,
                         @RequestParam(defaultValue = "active") String status,
                         @RequestParam(name = "phone_number", required = false) String phoneNumber,
                         RedirectAttributes redirectAttributes) {
        try {
            User existing = userFacade.getUserById(id.intValue());
            if (existing == null) {
                redirectAttributes.addFlashAttribute("error", "User not found.");
                return "redirect:/dashboard/users";
            }

            // Split name into firstName and lastName
            String[] nameParts = name.split(" ", 2);
            existing.setFirstName(nameParts[0]);
            existing.setLastName(nameParts.length > 1 ? nameParts[1] : "");
            existing.setEmail(email);
            if (password != null && !password.isBlank()) {
                existing.setPasswordHash(password); // Will be hashed by the service
            }
            existing.setRole(role);
            existing.setPhone(phoneNumber);

            userFacade.updateUser(existing);
            redirectAttributes.addFlashAttribute("success", "User updated successfully.");
        } catch (RemoteException e) {
            LOGGER.severe("Failed to update user: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to update user: " + e.getMessage());
        }
        return "redirect:/dashboard/users";
    }

    @PostMapping("/dashboard/users/delete/{id}")
    public String delete(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            boolean deleted = userFacade.deleteUser(id);
            redirectAttributes.addFlashAttribute(deleted ? "success" : "error",
                    deleted ? "User deleted successfully." : "Failed to delete user.");
        } catch (RemoteException e) {
            LOGGER.severe("Failed to delete user: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to delete user: " + e.getMessage());
        }
        return "redirect:/dashboard/users";
    }

    // Helper method to build error responses
    private ResponseEntity<Map<String, Object>> buildErrorResponse(String title, String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("error", title);
        response.put("message", message);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}