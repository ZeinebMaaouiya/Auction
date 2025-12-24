package com.auction.web.controller;

import com.auction.commons.models.Auction;
import com.auction.web.service.AuctionFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.rmi.RemoteException;
import java.util.List;

@Controller
public class MarketplaceController {

    @Autowired
    private AuctionFacade auctionFacade;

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

}
