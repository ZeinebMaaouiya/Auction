package com.auction.web.controller;

import com.auction.commons.models.Auction;
import com.auction.commons.models.User;
import com.auction.web.service.AuctionFacade;
import com.auction.web.service.UserFacade;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.rmi.RemoteException;
import java.util.List;

@Controller
public class MarketplaceController {

    @Autowired
    private AuctionFacade auctionFacade;

    @Autowired
    private UserFacade userFacade;

    @RequestMapping("/marketplace")
    public String index(Model model) throws RemoteException {
         List<Auction > auctions = auctionFacade.findAll();
        model.addAttribute("auctions", auctions);
        model.addAttribute("totalAuctions", auctions.size());
        return "marketplace";
    }

    @RequestMapping("/marketplace/{id}")
    public String auctionDetails(@org.springframework.web.bind.annotation.PathVariable long id, Model model) throws RemoteException {
        var auction = auctionFacade.getAuctionById(id);
        model.addAttribute("auction", auction);
        return "auction-details";
    }

    @PostMapping("/marketplace/{id}/bid")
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
            // Check if auction exists and is active
            Auction auction = auctionFacade.findById(id);
            if (auction == null) {
                redirectAttributes.addFlashAttribute("error", "Auction not found.");
                return "redirect:/marketplace/" + id;
            }

            if (!auctionFacade.isAuctionActive(id)) {
                redirectAttributes.addFlashAttribute("error", "This auction is not currently active.");
                return "redirect:/marketplace/" + id;
            }

            // Price validation
            if (bidAmount <= auction.getCurrentPrice()) {
                redirectAttributes.addFlashAttribute("error", "Your bid must be higher than the current price ($" + auction.getCurrentPrice() + ")");
                return "redirect:/marketplace/" + id;
            }

            // Balance validation
            Float availableBalance = userFacade.getAvailableBalance(user.getId());
            if (availableBalance < bidAmount.floatValue()) {
                redirectAttributes.addFlashAttribute("error", "Insufficient balance. Your available balance is $" + String.format("%.2f", availableBalance));
                return "redirect:/marketplace/" + id;
            }

            // Identify previous bidder to release their funds
            Long previousBidderId = auction.getWinnerId();
            Double previousBidAmount = auction.getCurrentPrice();

            // Hold balance for the bid
            userFacade.holdBalanceForBid(user.getId(), bidAmount.floatValue(), id);

            // Execute bid
            boolean success = auctionFacade.placeBid(id, bidAmount, user.getId());
            if (success) {
                redirectAttributes.addFlashAttribute("success", "Your bid of $" + bidAmount + " was placed successfully!");

                // Update the auction winner to the current high bidder
                auctionFacade.setWinner(id, user.getId());

                // Release balance for the previous bidder if there was one
                if (previousBidderId != null && !previousBidderId.equals(user.getId())) {
                    try {
                        userFacade.releaseHeldBalance(previousBidderId, previousBidAmount.floatValue(), id);
                    } catch (Exception e) {
                        // Log error but don't fail the request as the new bid is already placed
                        System.err.println("Failed to release balance for previous bidder " + previousBidderId + ": " + e.getMessage());
                    }
                }
            } else {
                redirectAttributes.addFlashAttribute("error", "Could not place bid. Please try again.");
            }

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "An error occurred: " + e.getMessage());
        }

        return "redirect:/marketplace/" + id;
    }

}
