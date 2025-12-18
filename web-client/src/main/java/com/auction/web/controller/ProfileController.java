package com.auction.web.controller;

import com.auction.commons.models.User;
import com.auction.commons.models.Wallet;
import com.auction.commons.models.WalletTransaction;
import com.auction.web.service.UserFacade;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.rmi.RemoteException;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final Logger LOGGER = Logger.getLogger(ProfileController.class.getName());

    @Autowired
    private UserFacade userFacade;

    @GetMapping
    public String profile(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        try {
            User sessionUser = (User) session.getAttribute("user");
            if (sessionUser == null) {
                return "redirect:/login";
            }
            try {
                User user = userFacade.getUserById(sessionUser.getId().intValue());
                if (user == null) {
                    session.invalidate();
                    return "redirect:/login";
                }
                session.setAttribute("user", user);
                model.addAttribute("user", user);
                
                try {
                    Wallet wallet = userFacade.getWalletByUserId(user.getId());
                    model.addAttribute("wallet", wallet);
                    
                    if (wallet != null) {
                        List<WalletTransaction> transactions = userFacade.getWalletTransactions(wallet.getId(), 5);
                        model.addAttribute("transactions", transactions);
                    } else {
                        model.addAttribute("transactions", Collections.emptyList());
                    }
                } catch (Exception e) {
                    LOGGER.warning("Could not fetch wallet/transactions: " + e.getMessage());
                    model.addAttribute("wallet", null);
                    model.addAttribute("transactions", Collections.emptyList());
                }
                
                return "profile";
            } catch (RemoteException e) {
                LOGGER.severe("Error fetching profile data: " + e.getMessage());
                e.printStackTrace();
                redirectAttributes.addFlashAttribute("error", "Service unavailable. Please try again later.");
                return "redirect:/login";
            }
        } catch (Exception e) {
            LOGGER.severe("Unexpected error in profile controller: " + e.getMessage());
            e.printStackTrace();
            throw e; // Re-throw to let global error handler or 500 page handle it
        }
    }
    
    @GetMapping("/edit")
    public String editProfile(HttpSession session, Model model) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/login";
        }
        
        try {
            User user = userFacade.getUserById(sessionUser.getId().intValue());
            model.addAttribute("user", user);
        } catch (RemoteException e) {
             model.addAttribute("user", sessionUser);
        }
        return "editProfile";
    }

    @PostMapping("/update")
    public String updateProfile(HttpSession session, 
                                @RequestParam String name, 
                                @RequestParam String email, 
                                @RequestParam(required = false) String phoneNumber,
                                RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/login";
        }

        try {
            User user = userFacade.getUserById(sessionUser.getId().intValue());
            user.setName(name);
            user.setEmail(email);
            if(phoneNumber != null) user.setPhoneNumber(phoneNumber);
            
            User updatedUser = userFacade.updateUser(user);
            session.setAttribute("user", updatedUser); // Update session
            
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (RemoteException e) {
            LOGGER.severe("Error updating profile: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to update profile.");
        }

        return "redirect:/profile";
    }

    @PostMapping("/password")
    public String changePassword(HttpSession session,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/login";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match.");
            return "redirect:/profile";
        }

        try {
            User user = userFacade.getUserById(sessionUser.getId().intValue());
            // In a real app, verify currentPassword here.
            user.setPassword(newPassword); 
            userFacade.updateUser(user);
            
            redirectAttributes.addFlashAttribute("success", "Password updated successfully.");
        } catch (RemoteException e) {
            LOGGER.severe("Error changing password: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to update password.");
        }
        return "redirect:/profile";
    }

    @PostMapping("/wallet/fund")
    public String fundWallet(HttpSession session,
                             @RequestParam Float amount,
                             RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/login";
        }

        try {
            userFacade.fundWallet(sessionUser.getId(), amount, "Deposit from profile");
            redirectAttributes.addFlashAttribute("success", "Funds added successfully.");
        } catch (RemoteException e) {
            LOGGER.severe("Error funding wallet: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to add funds: " + e.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/wallet/withdraw")
    public String withdrawWallet(HttpSession session,
                                 @RequestParam Float amount,
                                 RedirectAttributes redirectAttributes) {
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            return "redirect:/login";
        }

        try {
            userFacade.withdrawFromWallet(sessionUser.getId(), amount, "Withdrawal from profile");
            redirectAttributes.addFlashAttribute("success", "Withdrawal successful.");
        } catch (RemoteException e) {
            LOGGER.severe("Error withdrawing from wallet: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to withdraw: " + e.getMessage());
        }
        return "redirect:/profile";
    }
}
