package ru.coffeecoder.auth.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine; // Thymeleaf

    public void sendVerificationEmail(String to, String username, String confirmationUrl) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(to);
            helper.setSubject("Подтверждение регистрации на CoffeeCoder");

            // Подготовка контекста для шаблона
            Context context = new Context();
            context.setVariable("username", username);
            context.setVariable("confirmationUrl", confirmationUrl);

            String htmlContent = templateEngine.process("mail/email-confirmation", context);
            helper.setText(htmlContent, true); // true = HTML

            mailSender.send(message);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось отправить письмо", e);
        }
    }
}

