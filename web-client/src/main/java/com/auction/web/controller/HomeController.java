package com.auction.web.controller;

import com.auction.commons.models.User;
import com.auction.web.util.RoleUtils;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class HomeController {

    @RequestMapping("/")
    public String index(HttpSession session){
        // If user is already logged in, redirect to appropriate page
        User loggedInUser = (User) session.getAttribute("user");
        if (loggedInUser != null) {
            if (RoleUtils.isAdmin(loggedInUser)) {
                return "redirect:/dashboard";
            } else {
                return "redirect:/profile";
            }
        }
        return "index";
    }
}
