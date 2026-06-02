package ru.coffeecoder.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ru.coffeecoder.auth.domain.JwtRequest;
import ru.coffeecoder.auth.domain.JwtResponse;
import ru.coffeecoder.auth.domain.RefreshJwtRequest;
import ru.coffeecoder.auth.domain.dto.RegisterRequest;
import ru.coffeecoder.auth.entity.User;
import ru.coffeecoder.auth.entity.VerificationToken;
import ru.coffeecoder.auth.exception.AuthException;
import ru.coffeecoder.auth.repository.UserRepository;
import ru.coffeecoder.auth.repository.VerificationTokenRepository;
import ru.coffeecoder.auth.service.AuthService;
import ru.coffeecoder.auth.service.UserService;

import java.time.LocalDateTime;

@RestController
@RequestMapping("api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final VerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;

    public AuthController(AuthService authService, UserService userService, VerificationTokenRepository tokenRepository, UserRepository userRepository) {
        this.authService = authService;
        this.userService = userService;
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("login")
    public ResponseEntity<JwtResponse> login (@RequestBody JwtRequest authRequest) {
       final JwtResponse token = authService.login(authRequest);
        return ResponseEntity.ok(token);
    }

    @PostMapping("token")
    public ResponseEntity<JwtResponse> getNewAccessToken (@RequestBody RefreshJwtRequest request ) {
        final JwtResponse token = authService.getAccessToken(request.getRefreshToken());
        return ResponseEntity.ok(token);
    }

    @PostMapping("refresh")
    public ResponseEntity<JwtResponse> getNewRefreshToken(@RequestBody RefreshJwtRequest request) {
        final JwtResponse token = authService.refresh(request.getRefreshToken());
        return ResponseEntity.ok(token);
    }

    @PostMapping("register")
    public ResponseEntity<?> register( @RequestBody RegisterRequest registerRequest) {
        userService.register(registerRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body("Пользователь успешно зарегистрирован");
    }

   /* @GetMapping("confirm")
    public String confirmEmail(@RequestParam("token") String token, Model model) {
        try {
            VerificationToken verificationToken = tokenRepository.findByToken(token)
                    .orElseThrow(() -> new AuthException("Неверный или просроченный токен"));
            if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
                throw new AuthException("Токен подтверждения истек");
            }
            User user = verificationToken.getUser();
            user.setEmailConfirmed(true);
            userRepository.save(user);
            tokenRepository.delete(verificationToken);
            model.addAttribute("status", "success");
        } catch (AuthException e) {
            model.addAttribute("status", "error");
            model.addAttribute("errorMessage", e.getMessage());
        }
        return "email-confirmation-result";
    }*/
}
