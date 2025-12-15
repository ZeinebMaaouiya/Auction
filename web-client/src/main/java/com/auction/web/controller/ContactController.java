package com.auction.web.controller;

import com.auction.web.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.logging.Logger;

@Controller
public class ContactController {

    private static final Logger LOGGER = Logger.getLogger(ContactController.class.getName());

    @Autowired
    private EmailService emailService;

    @RequestMapping("/contact")
    public String index() {
        return "contact";
    }

    @PostMapping("/contact/submit")
    public String submitContactForm(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam String subject,
            @RequestParam String message,
            RedirectAttributes redirectAttributes) {
        
        try {
            // Send email to support team and confirmation to user
            emailService.sendContactFormEmail(firstName, lastName, email, phone, subject, message);
            
            redirectAttributes.addFlashAttribute("success", 
                "Thank you for contacting us! We've received your message and will respond within 24 hours.");
            LOGGER.info("Contact form submitted successfully from: " + email);
            
        } catch (Exception e) {
            LOGGER.severe("Failed to send contact form email: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", 
                "Sorry, there was an error sending your message. Please try again later or contact us directly at support@auctionhub.com");
        }
        
        return "redirect:/contact";
    }
}
