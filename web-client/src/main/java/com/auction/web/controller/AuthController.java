package com.auction.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class AuthController {

    // === LOGIN PAGE ===
    @RequestMapping("/login")
    public String loginPage() {
        return "signIn"; // corresponds to templates/login.html
    }

    // === SIGN UP / REGISTER PAGE ===
    @RequestMapping("/register")
    public String registerPage() {
        return "signUp"; // templates/signUp.html
    }

    // === RESET PASSWORD PAGE ===
    @RequestMapping("/reset-password")
    public String resetPasswordPage() {
        return "reset-password"; // templates/reset-password.html
    }
}