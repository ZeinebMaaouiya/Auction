package com.auction.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class MarketplaceController {

    @RequestMapping("/marketplace")
    public String index() {
        return "marketplace";
    }

    @RequestMapping("/marketplace/{id}")
    public String auctionDetails(@org.springframework.web.bind.annotation.PathVariable String id) {
        return "auction-details";
    }

}
