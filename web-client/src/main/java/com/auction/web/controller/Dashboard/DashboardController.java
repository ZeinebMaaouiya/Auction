package com.auction.web.controller.Dashboard;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class DashboardController {

    @RequestMapping("/dashboard")
    public String index() {
        return "/dashboard/index";
    }

    @GetMapping("/profile")
    public String profile() {
        return "profile"; // profile page under resources/templates/profile/
    }

    @GetMapping("/edit-profile")
    public String editProfile() {
        return "editProfile"; // edit profile page
    }
}
