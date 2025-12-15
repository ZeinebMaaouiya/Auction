package com.auction.web.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${contact.support.email:alahyane900@gmail.com}")
    private String supportEmail;

    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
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
}
