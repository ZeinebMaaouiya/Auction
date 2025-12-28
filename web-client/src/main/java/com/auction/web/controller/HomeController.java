package com.auction.web.controller;

import com.auction.commons.models.Auction;
import com.auction.web.service.AuctionFacade;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@Controller
public class HomeController {
    @Autowired
    private AuctionFacade auctionFacade;

    @RequestMapping("/")
    public String index(HttpSession session, Model model){
        try {
            List<Auction> allAuctions = auctionFacade.findAll();
            // Get the last 4 auctions
            List<Auction> latestAuctions = allAuctions.stream()
                    .limit(4)
                    .toList();
            model.addAttribute("latestAuctions", latestAuctions);
        } catch (Exception e) {
            model.addAttribute("latestAuctions", new ArrayList<>());
        }
        return "index";
    }
}
