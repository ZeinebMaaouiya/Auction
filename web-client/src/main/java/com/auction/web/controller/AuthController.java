package com.auction.web.controller;

import com.auction.commons.models.User;
import com.auction.web.service.AuthFacade;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.rmi.RemoteException;
import java.util.logging.Logger;

@Controller
public class AuthController {

    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());

    @Autowired
    private AuthFacade authFacade;

    @Value("${spring.security.oauth2.client.registration.google.client-id:disabled}")
    private String googleClientId;

    @Value("${spring.security.oauth2.client.registration.github.client-id:disabled}")
    private String githubClientId;

    // === LOGIN PAGE ===
    @GetMapping("/login")
    public String loginPage(Model model, HttpSession session) {
        // If user is already logged in, redirect to appropriate page
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser != null) {
            String role = loggedInUser.getRole();
            if (role != null && (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("admin"))) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/profile";
            }
        }
        
        // Check if OAuth is configured
        boolean googleOAuthEnabled = googleClientId != null && !googleClientId.isEmpty() 
            && !googleClientId.equals("disabled");
        boolean githubOAuthEnabled = githubClientId != null && !githubClientId.isEmpty()
            && !githubClientId.equals("disabled");
        
        model.addAttribute("googleOAuthEnabled", googleOAuthEnabled);
        model.addAttribute("githubOAuthEnabled", githubOAuthEnabled);
        return "signIn";
    }

    // === LOGIN POST ===
    @PostMapping("/login")
    public String login(@RequestParam String email,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        try {
            User user = authFacade.login(email, password);
            if (user != null) {
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getId());
                session.setAttribute("userEmail", user.getEmail());
                session.setAttribute("userRole", user.getRole());

                String role = user.getRole();
                if (role != null && (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("admin"))) {
                    return "redirect:/dashboard";
                } else {
                    return "redirect:/profile";
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "Invalid email or password");
                return "redirect:/login";
            }
        } catch (RemoteException e) {
            LOGGER.severe("Login failed due to remote error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Authentication service is unavailable. Please try again later.");
            return "redirect:/login";
        }
    }

    // === SIGN UP / REGISTER PAGE ===
    @GetMapping("/register")
    public String registerPage(Model model, HttpSession session) {
        // If user is already logged in, redirect to appropriate page
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser != null) {
            String role = loggedInUser.getRole();
            if (role != null && (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("admin"))) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/profile";
            }
        }
        
        // Check if OAuth is configured
        boolean googleOAuthEnabled = googleClientId != null && !googleClientId.isEmpty() 
            && !googleClientId.equals("disabled");
        boolean githubOAuthEnabled = githubClientId != null && !githubClientId.isEmpty()
            && !githubClientId.equals("disabled");
        
        model.addAttribute("googleOAuthEnabled", googleOAuthEnabled);
        model.addAttribute("githubOAuthEnabled", githubOAuthEnabled);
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
        user.setName(firstName + " " + lastName);
        user.setEmail(email);
        user.setPhoneNumber(phone);
        user.setPassword(password); // Will be hashed by AuthServiceImpl
        user.setRole("bidder");
        user.setStatus("active"); // Set default status

        try {
            boolean success = authFacade.register(user);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
                return "redirect:/login";
            } else {
                redirectAttributes.addFlashAttribute("error", "Email already exists");
                return "redirect:/register";
            }
        } catch (RemoteException e) {
            LOGGER.severe("Registration failed due to remote error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Authentication service is unavailable. Please try again later.");
            return "redirect:/register";
        }
    }

    // === RESET PASSWORD PAGE ===
    @GetMapping("/reset-password")
    public String resetPasswordPage(HttpSession session) {
        // If user is already logged in, redirect to appropriate page
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser != null) {
            String role = loggedInUser.getRole();
            if (role != null && (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("admin"))) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/profile";
            }
        }
        return "reset-password";
    }

    // === RESET PASSWORD POST ===
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String email,
                                RedirectAttributes redirectAttributes) {
        try {
            boolean success = authFacade.requestPasswordReset(email);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "Password reset link sent to your email");
            } else {
                redirectAttributes.addFlashAttribute("error", "Email not found");
            }
            return "redirect:/reset-password";
        } catch (RemoteException e) {
            LOGGER.severe("Password reset failed due to remote error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Authentication service is unavailable. Please try again later.");
            return "redirect:/reset-password";
        }
    }

    // === LOGOUT ===
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}