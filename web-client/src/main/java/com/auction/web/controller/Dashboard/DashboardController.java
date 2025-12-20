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
import java.util.logging.Logger;

@Controller
public class DashboardController {

    private static final Logger LOGGER = Logger.getLogger(DashboardController.class.getName());

    @Autowired
    private UserFacade userFacade;

    @RequestMapping("/dashboard")
    public String index(HttpSession session, RedirectAttributes redirectAttributes) {
        // Double-check: Only admins can access dashboard
        String userRole = (String) session.getAttribute("userRole");
        if (!RoleUtils.isAdmin(userRole)) {
            redirectAttributes.addFlashAttribute("error", "Access denied. Dashboard is only available for administrators.");
            return "redirect:/profile";
        }
        return "dashboard/index";
    }
}
