package com.xyren.fintra.service.impl;
import com.xyren.fintra.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Autowired
    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendEmail(String to, String subject, String body) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }

    @Override
    public void sendBudgetExceededEmail(String to, String categoryName, double budget, double total) {
        String subject = "Budget Alert: " + categoryName;
        String body = String.format(
                "⚠️ Your spending in category '%s' has exceeded the budget!\n\n" +
                        "Budget: %.2f\n" +
                        "Current Total: %.2f",
                categoryName, budget, total);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);

        mailSender.send(message);
    }
}
