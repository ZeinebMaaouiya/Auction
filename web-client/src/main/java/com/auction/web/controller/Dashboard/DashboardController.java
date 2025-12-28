package com.auction.web.controller.Dashboard;

import com.auction.commons.models.User;
import com.auction.commons.models.Wallet;
import com.auction.commons.models.WalletTransaction;
import com.auction.web.service.UserFacade;
import com.auction.web.util.RoleUtils;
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
import java.util.Map;
import java.util.stream.Collectors;
import java.util.logging.Logger;
import com.auction.web.service.AuctionFacade;

@Controller
public class DashboardController {

    private static final Logger LOGGER = Logger.getLogger(DashboardController.class.getName());

    @Autowired
    private UserFacade userFacade;

    @Autowired
    private AuctionFacade auctionFacade;

    @RequestMapping("/dashboard")
    public String index(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        // Double-check: Only admins can access dashboard
        String userRole = (String) session.getAttribute("userRole");
        if (!RoleUtils.isAdmin(userRole)) {
            redirectAttributes.addFlashAttribute("error", "Access denied. Dashboard is only available for administrators.");
            return "redirect:/profile";
        }

        try {
            List<com.auction.commons.models.Auction> allAuctions = auctionFacade.findAll();
            List<com.auction.commons.models.User> allUsers = userFacade.listUsers();

            // Calculate metrics
            long activeCount = allAuctions.stream().filter(a -> a.getEndTime().isAfter(java.time.LocalDateTime.now())).count();
            double totalRevenue = allAuctions.stream()
                    .filter(a -> a.getEndTime().isBefore(java.time.LocalDateTime.now()) && a.getWinnerId() != null)
                    .mapToDouble(com.auction.commons.models.Auction::getCurrentPrice)
                    .sum();

            // Get 5 most recent auctions for the table
            List<com.auction.commons.models.Auction> recentAuctions = allAuctions.stream()
                    .limit(5)
                    .toList();

            model.addAttribute("totalRevenue", totalRevenue);
            model.addAttribute("activeAuctionsCount", activeCount);
            model.addAttribute("totalUsersCount", allUsers.size());
            model.addAttribute("recentAuctions", recentAuctions);
            model.addAttribute("lastUpdated", java.time.LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")));

            // Chart Data: Categories
            Map<String, Long> categoryCounts = allAuctions.stream()
                    .collect(Collectors.groupingBy(com.auction.commons.models.Auction::getCategory, Collectors.counting()));
            model.addAttribute("categoryLabels", categoryCounts.keySet());
            model.addAttribute("categoryData", categoryCounts.values());

            // Chart Data: Simulating Monthly Revenue (Last 6 months)
            // In a real app, you would query transactions/bids for these months
            List<Double> monthlyRevenue = java.util.Arrays.asList(totalRevenue * 0.1, totalRevenue * 0.15, totalRevenue * 0.2, totalRevenue * 0.18, totalRevenue * 0.25, totalRevenue * 0.12);
            model.addAttribute("revenueData", monthlyRevenue);

        } catch (RemoteException e) {
            LOGGER.severe("Error loading dashboard data: " + e.getMessage());
            model.addAttribute("error", "Failed to fetch live data from servers.");
        }

        return "dashboard/index";
    }
}
