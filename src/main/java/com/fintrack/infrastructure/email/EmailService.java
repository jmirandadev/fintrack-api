package com.fintrack.infrastructure.email;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.math.BigDecimal;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public EmailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    @Async
    public void sendBudgetAlert(String toEmail, String userName,
                                 String categoryName, String currency,
                                 BigDecimal limitAmount, BigDecimal consumed) {
        try {
            Context context = new Context();
            context.setVariable("userName", userName);
            context.setVariable("categoryName", categoryName);
            context.setVariable("currency", currency);
            context.setVariable("limitAmount", limitAmount);
            context.setVariable("consumed", consumed);
            context.setVariable("exceeded", consumed.subtract(limitAmount));

            String html = templateEngine.process("email/budget-alert", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(toEmail);
            helper.setSubject("⚠️ Presupuesto superado — " + categoryName);
            helper.setText(html, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            // Log el error pero no interrumpe el flujo principal
            System.err.println("Error enviando email: " + e.getMessage());
        }
    }
}