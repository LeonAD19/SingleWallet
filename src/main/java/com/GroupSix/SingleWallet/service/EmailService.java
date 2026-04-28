package com.GroupSix.SingleWallet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        try {
            log.info("Attempting to send password reset email to: {}", toEmail);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject("SingleWallet \u2014 Password Reset");
            message.setText(
                "You requested a password reset for your SingleWallet account.\n\n" +
                "Use the verification code below to reset your password. It expires in 5 minutes.\n\n" +
                "Verification Code: " + resetToken + "\n\n" +
                "If you did not request this, please ignore this email."
            );
            mailSender.send(message);
            log.info("Password reset email sent successfully to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send password reset email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Email send failed: " + e.getMessage(), e);
        }
    }

    public void sendUsernameEmail(String toEmail, String username) {
        try {
            log.info("Attempting to send username email to: {}", toEmail);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject("SingleWallet \u2013 Your Username");
            message.setText(
                "Hello,\n\n" +
                "Your SingleWallet username is: " + username + "\n\n" +
                "If you did not request this, please ignore this email.\n\n" +
                "\u2013 The SingleWallet Team"
            );
            mailSender.send(message);
            log.info("Username email sent successfully to {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send username email to {}: {}", toEmail, e.getMessage(), e);
            throw new RuntimeException("Email send failed: " + e.getMessage(), e);
        }
    }
}
