package com.GroupSix.SingleWallet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Async
    public void sendPasswordResetEmail(String toEmail, String resetToken) {
        try {
            System.out.println(">>> EMAIL: attempting send to " + toEmail + " from " + fromAddress);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject("SingleWallet — Password Reset");
            message.setText(
                "You requested a password reset for your SingleWallet account.\n\n" +
                "Use the verification code below to reset your password. It expires in 5 minutes.\n\n" +
                "Verification Code: " + resetToken + "\n\n" +
                "If you did not request this, please ignore this email."
            );
            mailSender.send(message);
            System.out.println(">>> EMAIL: sent successfully to " + toEmail);
        } catch (Exception e) {
            System.err.println(">>> EMAIL ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
