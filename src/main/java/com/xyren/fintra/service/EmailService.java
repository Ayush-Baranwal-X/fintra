package com.xyren.fintra.service;

public interface EmailService {
    void sendEmail(String to, String subject, String body);
    void sendBudgetExceededEmail(String to, String categoryName, double budget, double total);
}
