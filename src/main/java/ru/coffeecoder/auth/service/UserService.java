package ru.coffeecoder.auth.service;

import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.coffeecoder.auth.domain.dto.RegisterRequest;
import ru.coffeecoder.auth.entity.User;
import ru.coffeecoder.auth.entity.UserRole;
import ru.coffeecoder.auth.exception.AuthException;
import ru.coffeecoder.auth.repository.UserRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<User> getByLogin(@NonNull String login) {

        return userRepository.findByLogin(login);
    }

    public User register(RegisterRequest request) {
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
        // Сохраняем
        return userRepository.save(user);
    }
}
