package com.auction.web.controller;

import com.auction.commons.models.User;
import com.auction.web.service.AuthServiceClient;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private AuthServiceClient authServiceClient;

    // === LOGIN PAGE ===
    @GetMapping("/login")
    public String loginPage() {
        return "signIn";
    }

    // === LOGIN POST ===
    @PostMapping("/login")
    public String login(@RequestParam String email, 
                       @RequestParam String password,
                       HttpSession session,
                       RedirectAttributes redirectAttributes) {
        User user = authServiceClient.login(email, password);
        if (user != null) {
            session.setAttribute("user", user);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userRole", user.getRole());
            
            // Redirect based on user role
            String role = user.getRole();
            if (role != null && (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("admin"))) {
                return "redirect:/dashboard";
            } else {
                // For BIDDER, USER, or any other role, redirect to profile
                return "redirect:/profile";
            }
        } else {
            redirectAttributes.addFlashAttribute("error", "Invalid email or password");
            return "redirect:/login";
        }
    }

    // === SIGN UP / REGISTER PAGE ===
    @GetMapping("/register")
    public String registerPage() {
        return "signUp";
    }

    // === REGISTER POST ===
    @PostMapping("/register")
    public String register(@RequestParam String firstName,
                          @RequestParam String lastName,
                          @RequestParam String email,
                          @RequestParam String phone,
                          @RequestParam String password,
                          @RequestParam String confirmPassword,
                          RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            return "redirect:/register";
        }

        User user = new User();
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(password); // Will be hashed by AuthServiceImpl
        user.setRole("USER");

        boolean success = authServiceClient.register(user);
        if (success) {
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/login";
        } else {
            redirectAttributes.addFlashAttribute("error", "Email already exists");
            return "redirect:/register";
        }
    }

    // === RESET PASSWORD PAGE ===
    @GetMapping("/reset-password")
    public String resetPasswordPage() {
        return "reset-password";
    }

    // === RESET PASSWORD POST ===
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String email,
                               RedirectAttributes redirectAttributes) {
        boolean success = authServiceClient.requestPasswordReset(email);
        if (success) {
            redirectAttributes.addFlashAttribute("success", "Password reset link sent to your email");
        } else {
            redirectAttributes.addFlashAttribute("error", "Email not found");
        }
        return "redirect:/reset-password";
    }

    // === LOGOUT ===
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}