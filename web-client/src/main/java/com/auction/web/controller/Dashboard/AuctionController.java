package com.auction.web.controller.Dashboard;

import com.auction.commons.models.Auction;
import com.auction.commons.models.User;
import com.auction.web.service.AuctionFacade;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.rmi.RemoteException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Controller
@RequestMapping("/dashboard/auctions")
public class AuctionController {

    private static final Logger LOGGER = Logger.getLogger(AuctionController.class.getName());

    @Autowired
    private AuctionFacade auctionFacade;

    // === LIST ALL AUCTIONS ===
    @GetMapping
    public String listAuctions(Model model, HttpSession session,
                               @RequestParam(required = false) String category,
                               @RequestParam(required = false) String search,
                               RedirectAttributes redirectAttributes) {
        try {
            List<Auction> auctions;

            if (category != null && !category.isEmpty()) {
                auctions = auctionFacade.findByCategory(category);
                model.addAttribute("selectedCategory", category);
            } else {
                auctions = auctionFacade.findAll();
            }

            List<Map<String, Object>> auctionData = new ArrayList<>();
            LocalDateTime now = LocalDateTime.now();

            for (Auction auction : auctions) {
                Map<String, Object> auctionMap = new HashMap<>();
                auctionMap.put("auction", auction);
                auctionMap.put("isActive", auction.getEndTime().isAfter(now));
                auctionData.add(auctionMap);
            }

            model.addAttribute("auctionData", auctionData);
            model.addAttribute("now", now);


            // Apply search filter if provided
            if (search != null && !search.trim().isEmpty()) {
                List<Auction> filteredAuctions = auctions.stream()
                        .filter(auction ->
                                auction.getTitle().toLowerCase().contains(search.toLowerCase()) ||
                                        (auction.getDescription() != null &&
                                                auction.getDescription().toLowerCase().contains(search.toLowerCase())))
                        .toList();
                model.addAttribute("auctions", filteredAuctions);
                model.addAttribute("searchQuery", search);
            } else {
                model.addAttribute("auctions", auctions);
            }

            // Get categories for filter dropdown
            List<String> categories = auctions.stream()
                    .map(Auction::getCategory)
                    .distinct()
                    .toList();
            model.addAttribute("categories", categories);

            // Check user session
            User user = (User) session.getAttribute("user");
            model.addAttribute("loggedInUser", user);

            return "dashboard/auctions/list";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to fetch auctions: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Auction service is unavailable. Please try again later.");
            return "redirect:/";
        }
    }

    // === VIEW SINGLE AUCTION ===
    @GetMapping("/{id}")
    public String viewAuction(@PathVariable Long id, Model model,
                              HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            Auction auction = auctionFacade.findById(id);  // Direct call

            if (auction == null) {
                redirectAttributes.addFlashAttribute("error", "Auction not found.");
                return "redirect:/dashboard/auctions";
            }

            model.addAttribute("auction", auction);

            // Check if auction is active
            boolean isActive = auctionFacade.isAuctionActive(id);
            model.addAttribute("isActive", isActive);

            // Check if auction has ended
            boolean hasEnded = auctionFacade.hasAuctionEnded(id);
            model.addAttribute("hasEnded", hasEnded);

            // Format dates for display
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
            model.addAttribute("formattedStartTime", auction.getStartTime().format(formatter));
            model.addAttribute("formattedEndTime", auction.getEndTime().format(formatter));

            // Check user session
            User user = (User) session.getAttribute("user");
            model.addAttribute("loggedInUser", user);

            // Check if user is the winner
            if (user != null && auction.getWinnerId() != null) {
                boolean isWinner = auction.getWinnerId().equals(user.getId());
                model.addAttribute("isWinner", isWinner);
            }

            return "dashboard/auctions/view";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to fetch auction with id " + id + ": " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Auction not found or service unavailable.");
            return "redirect:/dashboard/auctions";
        }
    }

    // === CREATE AUCTION PAGE ===
    @GetMapping("/create")
    public String createAuctionPage(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to create an auction.");
            return "redirect:/login";
        }

        // Check if user has permission (e.g., seller role)
        if (!user.getRole().equalsIgnoreCase("seller") && !user.getRole().equalsIgnoreCase("admin")) {
            redirectAttributes.addFlashAttribute("error", "You need seller privileges to create auctions.");
            return "redirect:/dashboard/auctions";
        }

        model.addAttribute("auction", new Auction());
        model.addAttribute("loggedInUser", user);

        // Set default start time (now + 1 hour)
        LocalDateTime defaultStartTime = LocalDateTime.now().plusHours(1);
        model.addAttribute("defaultStartTime", defaultStartTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Set default end time (now + 1 week)
        LocalDateTime defaultEndTime = LocalDateTime.now().plusWeeks(1);
        model.addAttribute("defaultEndTime", defaultEndTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        return "dashboard/auctions/create";
    }

    // === CREATE AUCTION POST ===
    @PostMapping("/create")
    public String createAuction(@ModelAttribute Auction auction,
                                @RequestParam String startTimeStr,
                                @RequestParam String endTimeStr,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to create an auction.");
            return "redirect:/login";
        }

        try {
            // Parse date strings
            LocalDateTime startTime = LocalDateTime.parse(startTimeStr);
            LocalDateTime endTime = LocalDateTime.parse(endTimeStr);

            auction.setStartTime(startTime);
            auction.setEndTime(endTime);

            // Validate auction
            auctionFacade.validateAuction(auction);

            // Create auction
            Auction createdAuction = auctionFacade.create(auction);

            redirectAttributes.addFlashAttribute("success",
                    "Auction '" + createdAuction.getTitle() + "' created successfully!");
            return "redirect:/dashboard/auctions/" + createdAuction.getId();
        } catch (Exception e) {
            LOGGER.severe("Failed to create auction: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to create auction: " + e.getMessage());
            redirectAttributes.addFlashAttribute("auction", auction);
            return "redirect:/dashboard/auctions/create";
        }
    }

    // === EDIT AUCTION PAGE ===
    @GetMapping("/{id}/edit")
    public String editAuctionPage(@PathVariable Long id, Model model,
                                  HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to edit an auction.");
            return "redirect:/login";
        }

        try {
            Auction auction = auctionFacade.getAuctionById(id);

            // Check if user has permission to edit
            // In a real app, you might check if user is the creator or admin
            if (!user.getRole().equalsIgnoreCase("admin")) {
                redirectAttributes.addFlashAttribute("error", "You don't have permission to edit this auction.");
                return "redirect:/dashboard/auctions/" + id;
            }

            model.addAttribute("auction", auction);
            model.addAttribute("loggedInUser", user);

            // Format dates for HTML datetime-local input
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");
            model.addAttribute("formattedStartTime", auction.getStartTime().format(formatter));
            model.addAttribute("formattedEndTime", auction.getEndTime().format(formatter));

            return "dashboard/auctions/edit";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to fetch auction for editing: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Auction not found or service unavailable.");
            return "redirect:/dashboard/auctions";
        }
    }

    // === EDIT AUCTION POST ===
    @PostMapping("/{id}/edit")
    public String editAuction(@PathVariable Long id,
                              @ModelAttribute Auction auction,
                              @RequestParam String startTimeStr,
                              @RequestParam String endTimeStr,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to edit an auction.");
            return "redirect:/login";
        }

        try {
            // Parse date strings
            LocalDateTime startTime = LocalDateTime.parse(startTimeStr);
            LocalDateTime endTime = LocalDateTime.parse(endTimeStr);

            auction.setStartTime(startTime);
            auction.setEndTime(endTime);

            // Validate auction
            auctionFacade.validateAuction(auction);

            // Update auction
            Auction updatedAuction = auctionFacade.update(id, auction);

            redirectAttributes.addFlashAttribute("success",
                    "Auction '" + updatedAuction.getTitle() + "' updated successfully!");
            return "redirect:/dashboard/auctions/" + id;
        } catch (Exception e) {
            LOGGER.severe("Failed to update auction: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to update auction: " + e.getMessage());
            return "redirect:/dashboard/auctions/" + id + "/edit";
        }
    }

    // === DELETE AUCTION ===
    @PostMapping("/{id}/delete")
    public String deleteAuction(@PathVariable Long id,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to delete an auction.");
            return "redirect:/login";
        }

        // Check if user has permission (admin only for safety)
        if (!user.getRole().equalsIgnoreCase("admin")) {
            redirectAttributes.addFlashAttribute("error", "Only administrators can delete auctions.");
            return "redirect:/dashboard/auctions/" + id;
        }

        try {
            auctionFacade.softDelete(id);
            redirectAttributes.addFlashAttribute("success", "Auction deleted successfully.");
            return "redirect:/dashboard/auctions";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to delete auction: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to delete auction: " + e.getMessage());
            return "redirect:/dashboard/auctions/" + id;
        }
    }

    // === PLACE BID ===
    @PostMapping("/{id}/bid")
    public String placeBid(@PathVariable Long id,
                           @RequestParam Double bidAmount,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to place a bid.");
            return "redirect:/login";
        }

        try {
            // Check if auction is active
            if (!auctionFacade.isAuctionActive(id)) {
                redirectAttributes.addFlashAttribute("error", "Cannot bid on inactive or ended auction.");
                return "redirect:/dashboard/auctions/" + id;
            }

            // Get current auction for validation
            Auction auction = auctionFacade.getAuctionById(id);
            if (bidAmount <= auction.getCurrentPrice()) {
                redirectAttributes.addFlashAttribute("error",
                        "Bid must be higher than current price: $" + auction.getCurrentPrice());
                return "redirect:/dashboard/auctions/" + id;
            }

            // Place bid
            boolean success = auctionFacade.placeBid(id, bidAmount, user.getId());
            if (success) {
                redirectAttributes.addFlashAttribute("success",
                        "Bid of $" + bidAmount + " placed successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Failed to place bid.");
            }

            return "redirect:/dashboard/auctions/" + id;
        } catch (RemoteException e) {
            LOGGER.severe("Failed to place bid: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to place bid: " + e.getMessage());
            return "redirect:/dashboard/auctions/" + id;
        }
    }

    // === SET WINNER (Admin only) ===
    @PostMapping("/{id}/set-winner")
    public String setWinner(@PathVariable Long id,
                            @RequestParam Long winnerId,
                            HttpSession session,
                            RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().equalsIgnoreCase("admin")) {
            redirectAttributes.addFlashAttribute("error", "Administrator access required.");
            return "redirect:/dashboard/auctions/" + id;
        }

        try {
            auctionFacade.setWinner(id, winnerId);
            redirectAttributes.addFlashAttribute("success", "Winner set successfully.");
            return "redirect:/dashboard/auctions/" + id;
        } catch (RemoteException e) {
            LOGGER.severe("Failed to set winner: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to set winner: " + e.getMessage());
            return "redirect:/dashboard/auctions/" + id;
        }
    }

    // === ACTIVE AUCTIONS PAGE ===
    @GetMapping("/active")
    public String activeAuctions(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            List<Auction> activeAuctions = auctionFacade.findActiveAuctions();
            model.addAttribute("auctions", activeAuctions);
            model.addAttribute("pageTitle", "Active Auctions");

            User user = (User) session.getAttribute("user");
            model.addAttribute("loggedInUser", user);

            return "dashboard/auctions/list";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to fetch active auctions: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Auction service is unavailable. Please try again later.");
            return "redirect:/dashboard/auctions";
        }
    }

    // === ENDING SOON PAGE ===
    @GetMapping("/ending-soon")
    public String endingSoonAuctions(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            List<Auction> endingSoon = auctionFacade.getAuctionsEndingSoon();
            model.addAttribute("auctions", endingSoon);
            model.addAttribute("pageTitle", "Auctions Ending Soon");

            User user = (User) session.getAttribute("user");
            model.addAttribute("loggedInUser", user);

            return "dashboard/auctions/list";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to fetch ending soon auctions: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Auction service is unavailable. Please try again later.");
            return "redirect:/dashboard/auctions";
        }
    }

    // === MY AUCTIONS (Placeholder - requires created_by field) ===
    @GetMapping("/my-auctions")
    public String myAuctions(Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to view your auctions.");
            return "redirect:/login";
        }

        try {
            // This is a placeholder - you'll need to implement proper filtering
            // based on your Auction entity structure
            List<Auction> allAuctions = auctionFacade.findAll();

            // Filter auctions where user is the winner (for now)
            List<Auction> userAuctions = allAuctions.stream()
                    .filter(auction -> user.getId().equals(auction.getWinnerId()))
                    .toList();

            model.addAttribute("auctions", userAuctions);
            model.addAttribute("pageTitle", "My Winning Auctions");
            model.addAttribute("loggedInUser", user);

            return "dashboard/auctions/list";
        } catch (RemoteException e) {
            LOGGER.severe("Failed to fetch user auctions: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error",
                    "Auction service is unavailable. Please try again later.");
            return "redirect:/dashboard/auctions";
        }
    }

    // === SEARCH AUCTIONS ===
    @GetMapping("/search")
    public String searchAuctions(@RequestParam String query,
                                 @RequestParam(required = false) String category,
                                 @RequestParam(required = false) Double minPrice,
                                 @RequestParam(required = false) Double maxPrice,
                                 Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            List<Auction> results = auctionFacade.searchAuctions(query, category, minPrice, maxPrice);
            model.addAttribute("auctions", results);
            model.addAttribute("pageTitle", "Search Results");
            model.addAttribute("searchQuery", query);

            User user = (User) session.getAttribute("user");
            model.addAttribute("loggedInUser", user);

            return "dashboard/auctions/list";
        } catch (RemoteException e) {
            LOGGER.severe("Search failed: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Search service unavailable.");
            return "redirect:/dashboard/auctions";
        }
    }
}