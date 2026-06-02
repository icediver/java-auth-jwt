package ru.coffeecoder.user.service;

import lombok.NonNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.coffeecoder.auth.controller.dto.RegisterRequest;
import ru.coffeecoder.user.repository.entity.User;
import ru.coffeecoder.user.repository.entity.UserRole;
import ru.coffeecoder.auth.repository.entity.VerificationToken;
import ru.coffeecoder.auth.exception.AuthException;
import ru.coffeecoder.user.repository.UserRepository;
import ru.coffeecoder.auth.repository.VerificationTokenRepository;
import ru.coffeecoder.auth.service.EmailService;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final VerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final JavaMailSender mailSender;
    private final String baseUrl;

    @Autowired
    public UserService(@Value("${app.base-url}") String baseUrl, UserRepository userRepository, PasswordEncoder passwordEncoder, VerificationTokenRepository tokenRepository, EmailService emailService, JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.mailSender = mailSender;
        this.baseUrl = baseUrl;
    }

    public Optional<User> getByLogin(@NonNull String login) {

        return userRepository.findByLogin(login);
    }

    public void register(RegisterRequest request) {
        // Проверка, существует ли пользователь
        if (userRepository.findByLogin(request.getLogin()).isPresent()) {
            throw new AuthException("Пользователь с таким логином уже существует");
        }
        // Кодируем пароль
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        // Создаём нового пользователя
        User user = new User();
        user.setLogin(request.getLogin());
        user.setPassword(encodedPassword);
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setRole(UserRole.USER); // роль по умолчанию
        user.setEmailConfirmed(false);
        // Сохраняем
        userRepository.save(user);

        //Генерация токена
        String token = UUID.randomUUID().toString();
        LocalDateTime expire = LocalDateTime.now().plusDays(1);
        VerificationToken verificationToken = new VerificationToken(user, token, expire);
        tokenRepository.save(verificationToken);

//      Формирование ссылки
        String verificationUrl = baseUrl + "/auth/confirm?token=" + token;
        emailService.sendVerificationEmail(user.getEmail(), user.getFirstName(), verificationUrl);
    }
}
