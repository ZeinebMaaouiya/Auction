package com.auction.web.controller.Dashboard;

import com.auction.commons.models.User;
import com.auction.commons.models.Wallet;
import com.auction.commons.models.WalletTransaction;
import com.auction.web.service.UserFacade;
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
@RequestMapping("/dashboard/wallets")
public class WalletController {

    private static final Logger LOGGER = Logger.getLogger(WalletController.class.getName());

    @Autowired
    private UserFacade userFacade;

    @GetMapping
    public String walletPage(@RequestParam(name = "userId", required = false) Long userId,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        try {
            List<User> users = userFacade.listUsers();
            model.addAttribute("users", users);

            if (userId != null) {
                Wallet wallet = userFacade.getWalletByUserId(userId);
                model.addAttribute("selectedUserId", userId);
                model.addAttribute("wallet", wallet);

                List<WalletTransaction> txs = userFacade.getWalletTransactions(wallet.getId(), 20);
                model.addAttribute("transactions", txs);
            } else {
                model.addAttribute("transactions", userFacade.getTransactions());
            }
        } catch (RemoteException e) {
            LOGGER.severe("Failed to load wallet data: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to load wallet data: " + e.getMessage());
            model.addAttribute("users", Collections.emptyList());
        }
        return "dashboard/wallets";
    }

    @PostMapping("/fund")
    public String fund(@RequestParam Long userId,
                       @RequestParam Float amount,
                       @RequestParam(required = false) String comment,
                       RedirectAttributes redirectAttributes) {
        try {
            userFacade.fundWallet(userId, amount, comment);
            redirectAttributes.addFlashAttribute("success", "Wallet funded successfully.");
        } catch (RemoteException e) {
            LOGGER.severe("Failed to fund wallet: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to fund wallet: " + e.getMessage());
        }
        return "redirect:/dashboard/wallets?userId=" + userId;
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestParam Long userId,
                           @RequestParam Float amount,
                           @RequestParam(required = false) String comment,
                           RedirectAttributes redirectAttributes) {
        try {
            userFacade.withdrawFromWallet(userId, amount, comment);
            redirectAttributes.addFlashAttribute("success", "Withdrawal completed.");
        } catch (RemoteException e) {
            LOGGER.severe("Failed to withdraw: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to withdraw: " + e.getMessage());
        }
        return "redirect:/dashboard/wallets?userId=" + userId;
    }
}

