package com.dijkstra.util;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    public void sendWelcomeEmail(String to, String nombre, String rol) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        Context context = new Context(Locale.getDefault());
        context.setVariable("nombre", nombre);
        context.setVariable("rol", rol);
        
        String htmlContent = templateEngine.process("bienvenida", context);
        
        helper.setTo(to);
        helper.setSubject("Bienvenido a Dijkstra App");
        helper.setText(htmlContent, true);
        helper.setFrom("noreply@dijkstra.com");
        
        mailSender.send(message);
    }
}
