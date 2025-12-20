package com.auction.web.controller;

import com.auction.commons.models.User;
import com.auction.web.service.AuthFacade;
import com.auction.web.service.EmailService;
import com.auction.web.util.RoleUtils;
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

    @Autowired
    private EmailService emailService;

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
            if (RoleUtils.isAdmin(loggedInUser)) {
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

                // Redirect based on role: admin -> dashboard, others -> profile
                if (RoleUtils.isAdmin(user)) {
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
            if (RoleUtils.isAdmin(loggedInUser)) {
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
    public String resetPasswordPage(@RequestParam(required = false) String token,
                                    Model model,
                                    HttpSession session) {
        // If user is already logged in, redirect to appropriate page
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser != null) {
            if (RoleUtils.isAdmin(loggedInUser)) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/profile";
            }
        }
        
        // If token is provided, show reset password form
        if (token != null && !token.isEmpty()) {
            model.addAttribute("token", token);
            return "reset-password-form";
        }
        
        // Otherwise show request reset form
        return "reset-password";
    }

    // === RESET PASSWORD POST (REQUEST RESET) ===
    @PostMapping("/reset-password")
    public String resetPassword(@RequestParam String email,
                                RedirectAttributes redirectAttributes) {
        try {
            String token = authFacade.requestPasswordReset(email);
            if (token != null) {
                // Get user to send email with their name
                User user = authFacade.getUserByEmail(email);
                String userName = user != null ? user.getName() : "User";
                
                // Send password reset email
                try {
                    LOGGER.info("Sending password reset email to: " + email);
                    emailService.sendPasswordResetEmail(email, userName, token);
                    LOGGER.info("Password reset email sent successfully to: " + email);
                    redirectAttributes.addFlashAttribute("success", "Password reset link sent to your email");
                } catch (Exception e) {
                    LOGGER.severe("Failed to send password reset email to " + email + ": " + e.getMessage());
                    e.printStackTrace();
                    redirectAttributes.addFlashAttribute("error", 
                            "Password reset token generated but email could not be sent: " + e.getMessage() + ". Please contact support.");
                }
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

    // === RESET PASSWORD WITH TOKEN (POST) ===
    @PostMapping("/reset-password/confirm")
    public String confirmResetPassword(@RequestParam String token,
                                        @RequestParam String password,
                                        @RequestParam String confirmPassword,
                                        RedirectAttributes redirectAttributes) {
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            redirectAttributes.addFlashAttribute("token", token);
            return "redirect:/reset-password?token=" + token;
        }

        if (password.length() < 6) {
            redirectAttributes.addFlashAttribute("error", "Password must be at least 6 characters long");
            redirectAttributes.addFlashAttribute("token", token);
            return "redirect:/reset-password?token=" + token;
        }

        try {
            boolean success = authFacade.resetPassword(token, password);
            if (success) {
                redirectAttributes.addFlashAttribute("success", "Password reset successful! Please login with your new password.");
                return "redirect:/login";
            } else {
                redirectAttributes.addFlashAttribute("error", "Invalid or expired reset token");
                return "redirect:/reset-password";
            }
        } catch (RemoteException e) {
            LOGGER.severe("Password reset failed due to remote error: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Authentication service is unavailable. Please try again later.");
            return "redirect:/reset-password?token=" + token;
        }
    }

    // === LOGOUT ===
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}