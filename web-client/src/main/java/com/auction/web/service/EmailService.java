package com.auction.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import java.util.logging.Logger;

@Service
public class EmailService {
    
    private static final Logger LOGGER = Logger.getLogger(EmailService.class.getName());
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${contact.support.email:alahyane900@gmail.com}")
    private String supportEmail;

    public void sendEmail(String to, String subject, String body) {
        try {
            LOGGER.info("Attempting to send email to: " + to);
            LOGGER.info("From email: " + fromEmail);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            LOGGER.info("Email sent successfully to: " + to);
        } catch (Exception e) {
            LOGGER.severe("Failed to send email to " + to + ": " + e.getMessage());
            e.printStackTrace();
            throw e; // Re-throw to let caller handle
        }
    }
    
    public void sendContactFormEmail(String firstName, String lastName, String email, 
                                     String phone, String subject, String message) {
        // Email to support team
        String supportSubject = "New Contact Form Submission: " + subject;
        String supportBody = buildSupportEmailBody(firstName, lastName, email, phone, subject, message);
        sendEmail(supportEmail, supportSubject, supportBody);
        
        // Confirmation email to user
        String userSubject = "Thank you for contacting AuctionHub";
        String userBody = buildConfirmationEmailBody(firstName, subject);
        sendEmail(email, userSubject, userBody);
    }
    
    private String buildSupportEmailBody(String firstName, String lastName, String email, 
                                        String phone, String subject, String message) {
        return String.format(
            "New contact form submission received:\n\n" +
            "Name: %s %s\n" +
            "Email: %s\n" +
            "Phone: %s\n" +
            "Subject: %s\n\n" +
            "Message:\n%s\n\n" +
            "---\n" +
            "This is an automated message from the AuctionHub contact form.",
            firstName, lastName, email, 
            phone != null && !phone.isEmpty() ? phone : "Not provided",
            subject, message
        );
    }
    
    private String buildConfirmationEmailBody(String firstName, String subject) {
        return String.format(
            "Dear %s,\n\n" +
            "Thank you for contacting AuctionHub. We have received your message regarding \"%s\".\n\n" +
            "Our support team will review your inquiry and respond within 24 hours.\n\n" +
            "If you have any urgent questions, please feel free to call us at +1 (555) 123-4567.\n\n" +
            "Best regards,\n" +
            "AuctionHub Support Team",
            firstName, subject
        );
    }
    
    public void sendPasswordResetEmail(String to, String name, String resetToken) {
        String subject = "Password Reset Request - AuctionHub";
        String resetUrl = "http://localhost:8080/reset-password?token=" + resetToken;
        String body = buildPasswordResetEmailBody(name, resetUrl);
        sendEmail(to, subject, body);
    }
    
    private String buildPasswordResetEmailBody(String name, String resetUrl) {
        return String.format(
            "Dear %s,\n\n" +
            "You have requested to reset your password for your AuctionHub account.\n\n" +
            "Click the link below to reset your password:\n" +
            "%s\n\n" +
            "This link will expire in 1 hour.\n\n" +
            "If you did not request a password reset, please ignore this email.\n\n" +
            "Best regards,\n" +
            "AuctionHub Support Team",
            name != null ? name : "User", resetUrl
        );
    }
}
