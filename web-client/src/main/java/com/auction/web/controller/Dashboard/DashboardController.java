package com.auction.web.controller.Dashboard;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {

    @RequestMapping("/dashboard")
    public String index(HttpSession session, RedirectAttributes redirectAttributes) {
        // Double-check: Only admins can access dashboard
        String userRole = (String) session.getAttribute("userRole");
        if (userRole == null || (!userRole.equalsIgnoreCase("ADMIN") && !userRole.equalsIgnoreCase("admin"))) {
            redirectAttributes.addFlashAttribute("error", "Access denied. Dashboard is only available for administrators.");
            return "redirect:/profile";
        }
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
