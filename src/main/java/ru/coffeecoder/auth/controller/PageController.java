package ru.coffeecoder.auth.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.coffeecoder.user.repository.entity.User;
import ru.coffeecoder.auth.repository.entity.VerificationToken;
import ru.coffeecoder.auth.exception.AuthException;
import ru.coffeecoder.user.repository.UserRepository;
import ru.coffeecoder.auth.repository.VerificationTokenRepository;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class PageController {

    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    @GetMapping("/api/auth/confirm")
    public String confirmEmail(@RequestParam("token") String token, Model model) {

        try {
            VerificationToken verificationToken = tokenRepository.findByToken(token).orElseThrow(() -> new AuthException("Нвеверный или просроченный токен"));
            if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
                throw new AuthException("Токен подтверждения истек");
            }
            User user = verificationToken.getUser();
            user.setEmailConfirmed(true);
            tokenRepository.delete(verificationToken);
            model.addAttribute("status", "success");
        } catch (AuthException e) {
            model.addAttribute("status", "error");
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "email-confirmation-result";
    }
}

